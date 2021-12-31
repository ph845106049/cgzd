package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.dto.AppProjectCommentDto;
import com.cgzd.common.account.vo.AppProjectCommentTagVo;
import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.account.vo.SysProjectCommentVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.ruoyi.StringUtils;
import com.cgzd.domain.account.mapper.SysProjectCommentMapper;
import com.cgzd.domain.account.mapper.SysProjectCommentTagMapper;
import com.cgzd.common.base.header.BaseHeader;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.log.LogPrint;
import com.cgzd.domain.account.entity.SysProjectCommentEntity;
import com.cgzd.domain.account.service.SysProjectCommentService;
import com.cgzd.teaching.feign.TeachingProjectFeign;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.poi.util.ArrayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cgzd.domain.account.entity.SysProjectCommentTagEntity;

import java.util.*;

import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.teaching.pojo.vo.project.ProjectDetail;
import org.springframework.transaction.annotation.Transactional;
import com.cgzd.common.account.enums.SysProjectComment.AuditFlagEnum;
import com.cgzd.common.account.enums.SysProjectComment.CommentTagEnum;
import javax.annotation.Resource;
import com.cgzd.domain.account.convert.AppProjectCommentConvert;
import com.cgzd.domain.account.convert.SysProjectCommentConvert;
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

	private static final Integer ZERO = 0;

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
		List<String> riskWords = checkCommentContentRiskWord(projectCommentDto.getCommentContent());

		if(riskWords.size() > 0)
		{
			projectCommentEntity.setAuditFlag(String.valueOf(AuditFlagEnum.AUDIT_FLAG_REJECT.getFlag()));
			projectCommentEntity.setCommentRiskWord(riskWords.toString());
		}else{
			projectCommentEntity.setAuditFlag(String.valueOf(AuditFlagEnum.AUDIT_FLAG_NOT.getFlag()));
			projectCommentEntity.setCommentRiskWord("");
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

		String userId = getHeaderUserId();

		return BaseResponse.success(checkUserIsAllowedToComment(userId,projectId));
	}

	/**
	 * app 端获取评价列表接口
	 * @param projectId
	 * @return BaseResponse<List<AppProjectCommentVo>>
	 */
	@Override
	@LogPrint
	public BaseResponse<PageInfo<AppProjectCommentVo>> list(String projectId,Integer pageNum ,Integer pageSize) throws Exception{

		if (Optional.ofNullable(projectId).isPresent()) {
			BaseResponse<List<ProjectDetail>> response = getProjectById(projectId);

			if(response.getData().size() <= 0L)
			{
				throw new CgzdBaseException("项目ID不存在");
			}
		}else{
			throw new CgzdBaseException("项目ID不能为空");
		}

        List<SysProjectCommentEntity> list = SysProjectCommentMapper.list(projectId);
		List<AppProjectCommentVo> listVo = appProjectCommentConvert.convert(list);

		// 获取tag 标签
		List<String> projectCommentIds = new ArrayList<>();

		listVo.forEach(item -> {
			projectCommentIds.add(String.valueOf(item.getId()));
		});

		List<SysProjectCommentTagEntity> tagList = SysProjectCommentTagMapper.list(projectCommentIds);

		tagList.forEach(item -> {

		});

        return BaseResponse.success(new PageInfo<>(listVo));
	}

	@Override
	@LogPrint
	public BaseResponse<PageInfo<SysProjectCommentVo>> list(
			String projectId,
			String auditFlag,
			Integer pageNum,
			Integer pageSize)throws Exception {

		List<SysProjectCommentEntity> list = SysProjectCommentMapper.list(projectId);
		List<SysProjectCommentVo> listVo = sysProjectCommentConvert.convert(list);



		return BaseResponse.success(new PageInfo<>(listVo));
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
		List<String> tagList = Optional.ofNullable(projectCommentDto.getCommentTag()).orElse(new ArrayList<String>());

		if(commentContent.isEmpty()  && tagList.size() <=0L )
		{
			throw new CgzdBaseException("评价内容和评价标签不能同时为空");
		}

		BaseResponse<List<ProjectDetail>> response = getProjectById(projectCommentDto.getProjectId());

		if(response.getData().size() <= 0L)
		{
			throw new CgzdBaseException("该项目ID不存在");
		}

//		tagList.forEach(tagId -> {
//			if (! EnumUtils.isValidEnum(CommentTagEnum.class, tagId))
//			{
//				throw new CgzdBaseException("标签ID不存在");
//			}
//		});

		ProjectDetail projectDetail = response.getData().get(0);

		projectCommentDto.setProjectName(projectDetail.getName());
		projectCommentDto.setCommentContent(commentContent);
		projectCommentDto.setCommentTag(tagList);

		return projectCommentDto;
	}

}
