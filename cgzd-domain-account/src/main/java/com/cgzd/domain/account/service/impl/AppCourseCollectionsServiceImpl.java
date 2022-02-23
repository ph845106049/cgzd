package com.cgzd.domain.account.service.impl;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.AppCourseCollectionDto;
import com.cgzd.common.account.enums.AppCollectionStatusEnum;
import com.cgzd.common.account.vo.AppCollectionStatusVo;
import com.cgzd.common.account.vo.AppCourseCollectionVo;
import com.cgzd.common.account.vo.CollectionCommonVo;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.convert.AppCourseCollectionsConvert;
import com.cgzd.domain.account.mapper.AppCourseCollectionsMapper;
import com.cgzd.domain.account.entity.AppCourseCollection;
import com.cgzd.domain.account.service.AppCourseCollectionsService;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.knowledge.KnowledgeFeign;
import com.cgzd.knowledge.vo.SysQuestionBankVo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @Classname AppCollectionsServiceImpl
 * @Author hongyu.guo
 * @Description 练习题收藏相关接口
 * @Date 2021/12/17 17:42
 */
@Service
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppCourseCollectionsServiceImpl implements AppCourseCollectionsService {

    private final AppCourseCollectionsMapper collectionsMapper;

    private final KnowledgeFeign knowledgeFeign;

    private final AppCourseCollectionsConvert collectionsConvert;
    @Resource
    private UniqueService uniqueService;

    /**
     * 已收藏
     */
    private final Integer FLAG = 2;

    /**
     * @Description 练习题收藏题或取消题
     * @param: collectionDto
     * @return: void
     * @Author: hongyu.guo
     * @Date: 2021/12/18 8:41
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collectionCourse(AppCourseCollectionDto collectionDto) {
        //收藏
        if (AppCollectionStatusEnum.ALREADY_COLLECTED.getCode().equals(collectionDto.getStatus())) {
            AppCourseCollection collection = AppCourseCollection.builder().id(uniqueService.getSnowKey()).courseId(collectionDto.getCourseId())
                    .userId(RequestInfoUtil.getUserId()).questionId(collectionDto.getQuestionId()).status(collectionDto.getStatus()).createUser(RequestInfoUtil.getUserId())
                    .updateUser(RequestInfoUtil.getUserId()).createTime(LocalDateTime.now()).updateTime(LocalDateTime.now()).build();
            //查询当前课次下是否有该题
            AppCourseCollection courseCollection = collectionsMapper.selectOne(collection);
            //如果之前收藏过该题，然后又取消了该题，证明数据库有该数据，直接修改状态
            if (Objects.nonNull(courseCollection)) {
                collectionsMapper.update(collection);
            } else {
                //新增
                collectionsMapper.insert(collection);
            }
        } else {
            //取消收藏
            AppCourseCollection collection = AppCourseCollection.builder().courseId(collectionDto.getCourseId())
                    .userId(RequestInfoUtil.getUserId()).questionId(collectionDto.getQuestionId()).status(collectionDto.getStatus())
                    .updateUser(RequestInfoUtil.getUserId()).updateTime(LocalDateTime.now()).build();
            collectionsMapper.update(collection);
        }
    }

    /**
     * @Description 收藏题列表
     * @param: collectionDto
     * @return: com.github.pagehelper.PageInfo<com.cgzd.common.account.vo.AppCourseCollectionVo>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 10:01
     */
    @Override
    public CollectionCommonVo selectPageList(AppCourseCollectionDto collectionDto) {
        if (Objects.isNull(collectionDto.getFlag())) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE, "flag标识不能为空");
        }
        List<Integer> statusList = Arrays.asList(AppCollectionStatusEnum.ALREADY_COLLECTED.getCode(), AppCollectionStatusEnum.CANCEL_COLLECTED.getCode());
        //只查询已收藏状态
        if (collectionDto.getFlag() == FLAG) {
            statusList = Arrays.asList(AppCollectionStatusEnum.ALREADY_COLLECTED.getCode());
        }
        int pageNum = (collectionDto.getPageNum() - 1) * collectionDto.getPageSize();
        collectionDto.setStatusList(statusList).setUserId(RequestInfoUtil.getUserId()).setPageNum(pageNum - (Objects.isNull(collectionDto.getCancelCount()) ? 0 : collectionDto.getCancelCount()));
        //根据用户Id查询用户收藏的练习题
        List<AppCourseCollection> list = collectionsMapper.selectList(collectionDto);
        //求已收藏总记录数
        int totalCount = collectionsMapper.selectListTotal(collectionDto);
        //entity转Vo
        List<AppCourseCollectionVo> convert = collectionsConvert.convert(list);
        return CollectionCommonVo.builder().list(convert).totalCount(totalCount).build();
    }

    /**
     * @Description 收藏题详情
     * @param: collectionDto
     * @return: com.cgzd.knowledge.vo.SysQuestionBankVo
     * @Author: hongyu.guo
     * @Date: 2021/12/18 11:44
     */
    @Override
    public SysQuestionBankVo selectOneDetail(AppCourseCollectionDto collectionDto) {
        //数据校验
        AppCourseCollection courseCollection = this.checkCourse(collectionDto);
        //查询当前课次挂载的题是否删除，删除则进行提示
        int count = collectionsMapper.selectCourseLessonById(courseCollection);
        if (count > 0) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE.getCode(), "该练习题已删除");
        }
        BaseResponse<List<SysQuestionBankVo>> response = knowledgeFeign.selectListByTitleId(Arrays.asList(courseCollection.getQuestionId()));
        return response.getData().get(0);
    }

    /**
     * @Description 数据校验
     * @param: collectionDto
     * @return: com.cgzd.domain.account.entity.AppCourseCollection
     * @Author: hongyu.guo
     * @Date: 2021/12/20 9:19
     */
    private AppCourseCollection checkCourse(AppCourseCollectionDto collectionDto) {
        if (Objects.isNull(collectionDto.getId())) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE, "字段缺失");
        }
        //通过Id查询题目Id和课次Id
        AppCourseCollection courseCollection = collectionsMapper.selectOneById(collectionDto);
        if (Objects.isNull(courseCollection)) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE, "没有当前数据");
        }
        return courseCollection;
    }

    /**
     * @Description 获取收藏状态
     * @param: collectionDto
     * @return: com.cgzd.common.account.vo.AppCollectionStatusVo
     * @Author: hongyu.guo
     * @Date: 2021/12/18 14:31
     */
    @Override
    public AppCollectionStatusVo getCourseStatus(AppCourseCollectionDto collectionDto) {
        if (Objects.isNull(collectionDto.getCourseId()) || Objects.isNull(collectionDto.getQuestionId())) {
            throw new CgzdBaseException(CodeConsEnum.ERROR_CODE, "字段缺失");
        }
        Integer status = 0;
        AppCourseCollection collection = AppCourseCollection.builder().userId(RequestInfoUtil.getUserId()).questionId(collectionDto.getQuestionId()).courseId(collectionDto.getCourseId()).build();
        AppCourseCollection courseCollection = collectionsMapper.selectOne(collection);
        if(Objects.isNull(courseCollection) ){
            status = AppCollectionStatusEnum.CANCEL_COLLECTED.getCode();
        }else{
            status = courseCollection.getStatus();
        }
        return AppCollectionStatusVo.builder().status(status).build();
    }
}
