package com.cgzd.domain.account.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.AppProjectCollectionDto;
import com.cgzd.common.account.enums.AppCollectionStatusEnum;
import com.cgzd.common.account.vo.AppCollectionStatusVo;
import com.cgzd.common.account.vo.AppProjectCollectionVo;
import com.cgzd.common.account.vo.CollectionCommonVo;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.convert.AppProjectCollectionConvert;
import com.cgzd.domain.account.mapper.AppProjectCollectionMapper;
import com.cgzd.domain.account.entity.AppProjectCollection;
import com.cgzd.domain.account.service.AppProjectCollectionService;
import com.cgzd.domain.account.service.UniqueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @Classname AppProjectCollectionServiceImpl
 * @Author hongyu.guo
 * @Description
 * @Date 2021/12/18 12:55
 */
@Service
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppProjectCollectionServiceImpl implements AppProjectCollectionService {

    private final AppProjectCollectionMapper collectionMapper;

    private final AppProjectCollectionConvert projectCollectionConvert;
    @Resource
    private UniqueService uniqueService;
    /**
     * 已收藏
     */
    private final Integer FLAG = 2;

    /**
     * @Description 收藏项目或取消项目
     * @param: collectionDto
     * @return: void
     * @Author: hongyu.guo
     * @Date: 2021/12/18 13:28
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collectionProject(AppProjectCollectionDto collectionDto) {
        //收藏
        if (AppCollectionStatusEnum.ALREADY_COLLECTED.getCode().equals(collectionDto.getStatus())) {
            AppProjectCollection collection = AppProjectCollection.builder().id(uniqueService.getSnowKey()).projectId(collectionDto.getProjectId())
                    .userId(RequestInfoUtil.getUserId()).status(collectionDto.getStatus()).createUser(RequestInfoUtil.getUserId())
                    .updateUser(RequestInfoUtil.getUserId()).createTime(LocalDateTime.now()).updateTime(LocalDateTime.now()).build();
            //查询是否有该项目
            AppProjectCollection projectCollection = collectionMapper.selectOne(collection);
            if (Objects.nonNull(projectCollection)) {
                collectionMapper.update(collection);
            } else {
                //新增
                collectionMapper.insert(collection);
            }
        } else {
            //取消收藏
            AppProjectCollection collection = AppProjectCollection.builder().projectId(collectionDto.getProjectId())
                    .userId(RequestInfoUtil.getUserId()).status(collectionDto.getStatus()).updateUser(RequestInfoUtil.getUserId()).updateTime(LocalDateTime.now()).build();
            collectionMapper.update(collection);
        }
    }

    /**
     * @Description 项目列表
     * @param: collectionDto
     * @return: com.github.pagehelper.PageInfo<com.cgzd.common.account.vo.AppCourseCollectionVo>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 14:53
     */
    @Override
    public CollectionCommonVo selectPageList(AppProjectCollectionDto collectionDto) {
        if (Objects.isNull(collectionDto.getFlag())) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE, "参数缺失");
        }
        List<Integer> statusList = Arrays.asList(AppCollectionStatusEnum.ALREADY_COLLECTED.getCode(), AppCollectionStatusEnum.CANCEL_COLLECTED.getCode());
        //只查询已收藏状态
        if (collectionDto.getFlag() == FLAG) {
            statusList = Arrays.asList(AppCollectionStatusEnum.ALREADY_COLLECTED.getCode());
        }
        int pageNum = (collectionDto.getPageNum() - 1) * collectionDto.getPageSize();
        //这里需要减去取消收藏的个数，不然为造成分页数据的丢失
        collectionDto.setStatusList(statusList).setUserId(RequestInfoUtil.getUserId()).setPageNum(pageNum - (Objects.isNull(collectionDto.getCancelCount()) ? 0 : collectionDto.getCancelCount()));
        //TODO 查询的表spring7之后要改为sys_teaching_project
        //根据用户Id查询用户收藏的练习题
        List<AppProjectCollection> appProjectCollections = collectionMapper.selectList(collectionDto);
        //求已收藏的总记录数
        int totalCount = collectionMapper.selectListCount(collectionDto);
        //转Vo
        List<AppProjectCollectionVo> list = projectCollectionConvert.convert(appProjectCollections);
        list.stream().forEach(s -> {
            if (!StringUtils.isEmpty(s.getProjectImage())) {
                JSONObject jsonObject = JSONObject.parseObject(s.getProjectImage());
                s.setProjectImage(jsonObject.getString("list"));
            }
        });
        return CollectionCommonVo.builder().list(list).totalCount(totalCount).build();
    }

    /**
     * @Description 获取项目详情
     * @param: collectionDto
     * @return: com.cgzd.common.account.vo.AppProjectCollectionVo
     * @Author: hongyu.guo
     * @Date: 2021/12/18 15:13
     */
    @Override
    public void selectOneDetail(AppProjectCollectionDto collectionDto) {
        if (Objects.isNull(collectionDto.getProjectId())) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE, "字段缺失");
        }
        //查询当前项目是否已删除
        int count = collectionMapper.selectOneByQuestionId(collectionDto);
        if (count > 0) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE.getCode(), "该项目已删除");
        }
        //查询当前项目是否已下架
        int count1 = collectionMapper.selectTeachingProjectById(collectionDto);
        if (count1 > 0) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE.getCode(), "该项目已下架");
        }
    }

    /**
     * @Description 获取收藏状态
     * @param: collectionDto
     * @return: com.cgzd.common.account.vo.AppCollectionStatusVo
     * @Author: hongyu.guo
     * @Date: 2021/12/20 8:42
     */
    @Override
    public AppCollectionStatusVo getProjectStatus(AppProjectCollectionDto collectionDto) {
        Integer status = 0;
        if (Objects.isNull(collectionDto.getProjectId())) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE, "字段缺失");
        }
        AppProjectCollection collection = AppProjectCollection.builder().userId(RequestInfoUtil.getUserId()).projectId(collectionDto.getProjectId()).build();
        AppProjectCollection projectCollection = collectionMapper.selectOne(collection);
        if (Objects.isNull(projectCollection)) {
            status = AppCollectionStatusEnum.CANCEL_COLLECTED.getCode();
        } else {
            status = projectCollection.getStatus();
        }
        return AppCollectionStatusVo.builder().status(status).build();
    }
}
