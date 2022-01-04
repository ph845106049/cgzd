package com.cgzd.domain.account.service.impl;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.AppProjectCommentDto;
import com.cgzd.common.account.dto.projectcomment.AppCommentQueryDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentAuditDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentQueryDto;
import com.cgzd.common.account.vo.AppProjectCommentTagVo;
import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.account.vo.SysProjectCommentVo;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.ruoyi.StringUtils;
import com.cgzd.domain.account.constants.PageInfoCons;
import com.cgzd.domain.account.mapper.AppUserInfoMapper;
import com.cgzd.domain.account.mapper.SysProjectCommentMapper;
import com.cgzd.domain.account.mapper.SysProjectCommentTagMapper;
import com.cgzd.common.base.header.BaseHeader;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.log.LogPrint;
import com.cgzd.domain.account.entity.SysProjectCommentEntity;
import com.cgzd.domain.account.service.AccountService;
import com.cgzd.domain.account.service.SysProjectCommentService;
import com.cgzd.teaching.feign.TeachingProjectFeign;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.poi.util.ArrayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cgzd.domain.account.entity.SysProjectCommentTagEntity;
import java.lang.reflect.Array;
import java.util.*;
import java.util.stream.Collectors;
import com.cgzd.knowledge.UpsFeign;
import com.cgzd.knowledge.vo.UpsAppFeignVo;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.teaching.pojo.vo.project.ProjectDetail;
import org.springframework.transaction.annotation.Transactional;
import com.cgzd.common.account.enums.SysProjectComment.AuditFlagEnum;
import com.cgzd.common.account.enums.SysProjectComment.CommentTagEnum;
import javax.annotation.Resource;
import com.cgzd.domain.account.convert.AppProjectCommentConvert;
import com.cgzd.domain.account.convert.SysProjectCommentConvert;
import com.cgzd.domain.account.entity.AppUserInfo;

/**
 * app项目评价service impl
 *
 * @author zzj
 * @date 2021-12-30 11:14:35
 */
@Service
@Slf4j
public  class SysProjectCommentServiceImpl extends BaseHeader implements SysProjectCommentService {

	@Resource
	private SysProjectCommentMapper SysProjectCommentMapper;

	@Resource
	private SysProjectCommentTagMapper SysProjectCommentTagMapper;

	@Resource
	private AppProjectCommentConvert appProjectCommentConvert;

	@Resource
	private SysProjectCommentConvert sysProjectCommentConvert;

	@Resource
	private TeachingProjectFeign teachingProjectFeign;

	@Resource
	private AppUserInfoMapper appUserInfoMapper;

	@Resource
	private UpsFeign upsFeign;

	private static final Integer ZERO = 0;

	private static final Integer COMMENT_TARGET_TYPE = 3; //评价点赞类型
	private static final Integer COMMENT_IS_UP = 1; //是否点赞标记

	@Override
	@LogPrint
	@Transactional(rollbackFor = Exception.class)
	public BaseResponse<Boolean> add(AppProjectCommentDto appProjectCommentDto) throws Exception{

        String userId = Optional.ofNullable(getHeaderUserId()).orElse("");

		if(userId.isEmpty())
		{
			throw new CgzdBaseException("请先登录");
		}

		AppProjectCommentDto projectCommentDto = checkAndAppProjectCommentDto(appProjectCommentDto);
		SysProjectCommentEntity projectCommentEntity = new SysProjectCommentEntity();

		projectCommentEntity.setUserId(userId);
		String id = String.valueOf(SnowflakeUtil.init(ZERO));
		projectCommentEntity.setId(id);
		projectCommentEntity.setProjectId(projectCommentDto.getProjectId());
		projectCommentEntity.setProjectName(projectCommentDto.getProjectName());

		//保存评论表
		//仅有评价标签没有内容 自动过审
		if(projectCommentDto.getCommentContent().isEmpty())
		{
			projectCommentEntity.setAuditFlag(AuditFlagEnum.AUDIT_FLAG_ACCEPT.getFlag());
			projectCommentEntity.setCommentRiskWord("");
		}//存在内容 ，校验内容是否包含敏感词，包含自动失败，否则等待审核
		else{
			List<String> riskWords = checkCommentContentRiskWord(projectCommentDto.getCommentContent());

			if(riskWords.size() > 0)
			{
				projectCommentEntity.setAuditFlag(AuditFlagEnum.AUDIT_FLAG_REJECT.getFlag());
				projectCommentEntity.setCommentRiskWord(riskWords.toString());
			}else{
				projectCommentEntity.setAuditFlag(AuditFlagEnum.AUDIT_FLAG_NOT.getFlag());
				projectCommentEntity.setCommentRiskWord("");
			}
		}


		projectCommentEntity.setCommentContent(projectCommentDto.getCommentContent());
		projectCommentEntity.setCreateTime(new Date());
		projectCommentEntity.setCreateUser(userId);
		Integer insertRowCount = SysProjectCommentMapper.add(projectCommentEntity);

		if( insertRowCount <= 0)
		{
			throw new CgzdBaseException("保存提交评论失败");
		}

		// 保存评价标签
		List<SysProjectCommentTagEntity> tagList = new ArrayList<>();
		projectCommentDto.getCommentTag().forEach(tagId -> {
			SysProjectCommentTagEntity tagEntity = new SysProjectCommentTagEntity();
			tagEntity.setProjectCommentId(id);
			tagEntity.setCommentTagId(tagId);
			tagEntity.setId(String.valueOf(SnowflakeUtil.init(ZERO)));
			tagList.add(tagEntity);
		});

		SysProjectCommentTagMapper.insertBatch(tagList);

		return BaseResponse.success(true);
	}

	@Override
	@LogPrint
	public BaseResponse<Boolean> check(String projectId) {

		String userId = Optional.ofNullable(getHeaderUserId()).orElse("");

		if(userId.isEmpty())
		{
			return BaseResponse.error(CodeConsEnum.CERTIFICATE_CHECK_OPERATION_FAIL.getCode(),"请先登录");
		}

		if(Objects.isNull(projectId))
		{
			return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(),"项目ID不能为空");
		}

		return BaseResponse.success(checkUserIsAllowedToComment(userId,projectId));
	}

	/**
	 * app 端获取评价列表接口
	 * @param projectId
	 * @return BaseResponse<List<AppProjectCommentVo>>
	 */
	@Override
	@LogPrint
	public BaseResponse<PageInfo<AppProjectCommentVo>> list(String projectId, AppCommentQueryDto queryDto) throws Exception{

		String userId = getHeaderUserId();


		if (Objects.isNull(projectId)) {
			throw new CgzdBaseException("项目ID不能为空");
		}
		PageInfo pageInfo = PageHelper.
				startPage(
						Optional.ofNullable(queryDto.getPageNum()).orElse(PageInfoCons.DEFAULT_PAGE_NUM),
						Optional.ofNullable(queryDto.getPageSize()).orElse(PageInfoCons.DEFAULT_PAGE_SIZE)
				).doSelectPageInfo(
				() -> SysProjectCommentMapper.listForApp(projectId)
		);
		// 获取tag 标签
		List<SysProjectCommentEntity> list = pageInfo.getList();
		List<AppProjectCommentVo> listVo = appProjectCommentConvert.convert(list);


		List<String> projectCommentIds = new ArrayList<>();
		List<Long> userIds = new ArrayList<>();
		list.forEach(item -> {
			projectCommentIds.add(String.valueOf(item.getId()));
			userIds.add(Long.valueOf(item.getUserId()));
		});

		//tag list
		List<SysProjectCommentTagEntity> tagList = SysProjectCommentTagMapper.listByProjectCommentIds(projectCommentIds);


		Map<String,List<String>> tagListMap = getCommentTagMapByTagList(tagList);
		Map<String,Boolean> upMaps = getCommentUpMapByUserIdAndProjectIds(userId,projectCommentIds);
		Map<String,AppUserInfo> userMaps = getAppUserInfoMapByUserIds(userIds);

		listVo.forEach(item -> {
			//评价标签展示
			List<String> tagIds =  Optional
					.ofNullable(tagListMap.get(String.valueOf(item.getId())))
					.orElse(new ArrayList<>());
			item.setCommentTag(tagIds);
			item.setCommentTagLabel(CommentTagEnum.getNameByIds(tagIds));
			//评价是否点赞
			Boolean isUp = Optional.ofNullable(upMaps.get(String.valueOf(item.getId())))
							.orElse(false);
			item.setIsUp(isUp);
			//用户头像，昵称
			AppUserInfo userInfo = Optional
					.ofNullable(userMaps.get(item.getUserId()))
					.orElse(new AppUserInfo());
			item.setUserName(Optional.ofNullable(userInfo.getNickName()).orElse(""));
			item.setUserAvatar(Optional.ofNullable(userInfo.getAvatar()).orElse(""));
		});
		pageInfo.setList(listVo);
        return BaseResponse.success(pageInfo);
	}

	/**
	 * 根据给定的评价ID,获取对应的标签
	 * @param tagList
	 * @return
	 */
	public Map<String,List<String>> getCommentTagMapByTagList(List<SysProjectCommentTagEntity> tagList)
	{
		Map<String,List<String>> tagListMap = new HashMap<>();
		tagList.forEach(item -> {
			String mapKey = String.valueOf(item.getProjectCommentId());
			if(tagListMap.containsKey(mapKey))
			{
				List<String> mapList = tagListMap.get(mapKey);
				mapList.add(String.valueOf(item.getCommentTagId()));
				tagListMap.put(mapKey, mapList);
			}else{
				List<String> mapList = new ArrayList<>();
				mapList.add(String.valueOf(item.getCommentTagId()));
				tagListMap.put(mapKey, mapList);
			}
		});
		return tagListMap;
	}

	public Map<String,AppUserInfo> getAppUserInfoMapByUserIds(List<Long> userIds){

		Map<String,AppUserInfo> userMaps = new HashMap<>();

		if(userIds.size() > 0)
		{
			List<AppUserInfo> userList = appUserInfoMapper.findAppUserInfoByUserIdList(
					userIds.stream().distinct().collect(Collectors.toList()));

			if(userList.size() > 0)
			{
				userList.forEach(item -> {
					userMaps.put(String.valueOf(item.getUserId()), item);
				});
			}
		}


		return userMaps;

	}

	public Map<String,Boolean> getCommentUpMapByUserIdAndProjectIds(String userId,List<String> projectIds)
	{

		Map<String,Boolean> upMaps = new HashMap<>();

		if(Objects.nonNull(userId) && Objects.nonNull(projectIds) && projectIds.size() > 0)
		{
			//todo 加上占位符 获取 哄啸feign  用户点赞数据
			String ids = projectIds.stream().collect(Collectors.joining(","));
			log.debug("ids:{}",ids);

			try{
				BaseResponse<List<UpsAppFeignVo>> response = upsFeign.getIsUps(
						Long.valueOf(userId),
						COMMENT_TARGET_TYPE,
						ids
				);

				if(Objects.isNull(response) || Objects.isNull(response.getData()))
				{
					log.error("请求feign 获取 knowledge 失败:{}",ids);
					//throw new CgzdBaseException("点赞服务系统异常，请稍后重试");
				}
				else{
					//处理逻辑
					if(response.getData().size() > 0)
					{
						response.getData().forEach(item -> {
							upMaps.put(String.valueOf(item.getTargetId()),COMMENT_IS_UP.equals(item.getIsUps()));
						});
					}
				}
			}catch(Throwable e){

				log.error("请求feign 获取 knowledge 失败:{}",ids,e);
				//throw new CgzdBaseException("点赞服务系统异常，请稍后重试");
			}
		}

		return upMaps;
	}

	@Override
	@LogPrint
	public BaseResponse<PageInfo<SysProjectCommentVo>> list(SysCommentQueryDto queryDto)throws Exception {

		PageInfo pageInfo = PageHelper.
				startPage(
						Optional.ofNullable(queryDto.getPageNum()).orElse(PageInfoCons.DEFAULT_PAGE_NUM),
						Optional.ofNullable(queryDto.getPageSize()).orElse(PageInfoCons.DEFAULT_PAGE_SIZE)
				).doSelectPageInfo(
				() -> SysProjectCommentMapper.listForAdmin(queryDto)
		);
		// 获取tag 标签
		List<SysProjectCommentEntity> list = pageInfo.getList();
		List<SysProjectCommentVo> listVo = sysProjectCommentConvert.convert(list);

		listVo.forEach(item -> {
			//审核标签说明
			item.setAuditFlagLabel(
					Optional
							.ofNullable(AuditFlagEnum.getFlagLabel(item.getAuditFlag()))
							.orElse("")
			);
			//风险词raw
			List<String> rawRiskWord = Optional
					.ofNullable(Arrays.asList(item.getCommentRiskWord().split(",")))
					.orElse(new ArrayList<>());
			item.setCommentRiskWordRaw(rawRiskWord);

		});


		List<String> projectCommentIds = new ArrayList<>();
		pageInfo.setList(listVo);

		return BaseResponse.success(pageInfo);
	}

	@Override
	@LogPrint
	public BaseResponse<Boolean> delete(String id) {
		String userId = getHeaderUserId();

		return BaseResponse.success(false);
	}

	/**
	 * 评价标签列表
	 * @return
	 */
	@Override
	@LogPrint
	public BaseResponse<List<AppProjectCommentTagVo>> tagList()
	{
		List<AppProjectCommentTagVo> tagList = new ArrayList<>();

		for (CommentTagEnum tag : CommentTagEnum.values())
		{
			AppProjectCommentTagVo tagVo = new AppProjectCommentTagVo();
			tagVo.setId(String.valueOf(tag.getId()));
			tagVo.setName(String.valueOf(tag.getName()));
			tagList.add(tagVo);
		}

		return BaseResponse.success(tagList);
	}

	@Override
	@LogPrint
	public BaseResponse<AppProjectCommentVo> findByIdForApp(String id)
	{
		if(Objects.isNull(id))
		{
			return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(),"评价ID不能为空");
		}

		SysProjectCommentEntity projectComment = SysProjectCommentMapper.findByIdForApp(id);

		if(Objects.isNull(projectComment))
		{
			return BaseResponse.error(CodeConsEnum.DATA_NOT_EXIST.getCode(),"评价详情不存在");
		}
		// entity => vo
		AppProjectCommentVo projectCommentVo = appProjectCommentConvert.convert(projectComment);

		List<SysProjectCommentTagEntity> tagList = SysProjectCommentTagMapper
				.listByProjectCommentIds(Arrays.asList(id));


		if(tagList.size() > 0)
		{
			Map<String,List<String>> tagListMap = getCommentTagMapByTagList(tagList);
			List<String> tagIds = Optional
					.ofNullable(tagListMap.get(id))
					.orElse(new ArrayList<>());
			projectCommentVo.setCommentTag(tagIds);
			projectCommentVo.setCommentTagLabel(CommentTagEnum.getNameByIds(tagIds));
		}else{
			projectCommentVo.setCommentTag(new ArrayList<>());
			projectCommentVo.setCommentTag(new ArrayList<>());
		}

		return BaseResponse.success(projectCommentVo);


	}

	public BaseResponse<SysProjectCommentVo> findByIdForAdmin(String id)
	{
		if(Objects.isNull(id))
		{
			return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(),"评价ID不能为空");
		}

		SysProjectCommentEntity projectComment = SysProjectCommentMapper.findByIdForAdmin(id);

		if(Objects.isNull(projectComment))
		{
			return BaseResponse.error(CodeConsEnum.DATA_NOT_EXIST.getCode(),"评价详情不存在");
		}
		// entity => vo
		SysProjectCommentVo projectCommentVo = sysProjectCommentConvert.convert(projectComment);

		//审核标签说明
		projectCommentVo.setAuditFlagLabel(
				Optional
						.ofNullable(AuditFlagEnum.getFlagLabel(projectCommentVo.getAuditFlag()))
						.orElse("")
		);
		//风险词raw
		List<String> rawRiskWord = Optional
				.ofNullable(Arrays.asList(projectCommentVo.getCommentRiskWord().split(",")))
				.orElse(new ArrayList<>());
		projectCommentVo.setCommentRiskWordRaw(rawRiskWord);


		return BaseResponse.success(projectCommentVo);
	}

	/**
	 * 审核操作
	 * @param auditDto
	 * @return
	 */
	@Override
	@LogPrint
	public BaseResponse<Boolean> audit(SysCommentAuditDto auditDto) {

		if(Objects.isNull(auditDto.getIds()))
		{
			return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(),"要操作的ID不能为空");
		}

		String userId = getHeaderUserId();

		if(Objects.isNull(userId))
		{
			return BaseResponse.error(CodeConsEnum.CERTIFICATE_CHECK_OPERATION_FAIL.getCode(),"请先登录");
		}
		//校验id
		//todo

		auditDto.setAuditUser(userId);
		auditDto.setAuditTime(new Date());

		if(SysProjectCommentMapper.audit(auditDto) > ZERO)
		{
			return BaseResponse.success(true);
		}else{
			return BaseResponse.error(CodeConsEnum.OPERATE_ERROR.getCode(),"审核失败");
		}


	}

	/**
	 * 校验用户是否允许评论
	 * @param userId
	 * @param projectId
	 * @return boolean
	 */
	protected boolean checkUserIsAllowedToComment(String userId, String projectId)
	{
		//todo 后期加上海通feign查询用户课程时长
		//先随机返回true or false
		final double randomNum = Math.random();
		return randomNum > 100.0;
	}

	/**
	 * 获取feign 调取课程接口
	 * @param projectId
	 * @return
	 */
	protected BaseResponse<List<ProjectDetail>> getProjectById(String projectId)
	{
		List<Long> queryIds = new ArrayList<>();
		queryIds.add(Long.valueOf(projectId));
		log.info("feign 接口参数:{}",queryIds.toString());
		BaseResponse<List<ProjectDetail>> response = teachingProjectFeign.getProjects(queryIds);
		return response;
	}

	/**
	 * 校验风险词
	 * @param commentContent
	 * @return
	 */
	protected List<String> checkCommentContentRiskWord(String commentContent)
	{
		//todo 调用feign 接口 获取数据，目前先略过 @刘钟君

		List<String> list = new ArrayList<>();

		return list;

	}

	/**
	 * 校验提交参数 存在异常抛出
	 * @param projectCommentDto
	 * @throws Exception
	 */
	protected AppProjectCommentDto checkAndAppProjectCommentDto (AppProjectCommentDto projectCommentDto) throws Exception{

		String commentContent = Optional.ofNullable(projectCommentDto.getCommentContent()).orElse("");
		List<String> tagList = Optional.ofNullable(projectCommentDto.getCommentTag()).orElse(new ArrayList<>());

		if(commentContent.isEmpty()  && tagList.size() <=0L )
		{
			throw new CgzdBaseException("评价内容和评价标签不能同时为空");
		}

		String projectId = String.valueOf(projectCommentDto.getProjectId());
		BaseResponse<List<ProjectDetail>> response = getProjectById(projectId);

		if( Objects.isNull(response) && Objects.isNull(response.getData()))
		{
			log.error("调用cgzd-feign-teacher失败 project_id={}",projectId);
			throw new CgzdBaseException("调用查询项目服务API失败");
		}else if(response.getData().size() <= 0L)
		{
			throw new CgzdBaseException("该项目ID不存在");
		}

		//校验标签ID
		if(!CommentTagEnum.checkIdExists(tagList))
		{
			throw new CgzdBaseException("标签ID非法");
		}

		ProjectDetail projectDetail = response.getData().get(0);

		projectCommentDto.setProjectName(projectDetail.getName());
		projectCommentDto.setCommentContent(commentContent);
		projectCommentDto.setCommentTag(tagList);

		return projectCommentDto;
	}

}
