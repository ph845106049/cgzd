package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppCourseCollectionDto;
import com.cgzd.common.account.vo.AppCollectionStatusVo;
import com.cgzd.common.account.vo.AppCourseCollectionVo;
import com.cgzd.common.account.vo.CollectionCommonVo;
import com.cgzd.common.pojo.system.questions.vo.SysQuestionBankVo;
import com.github.pagehelper.PageInfo;

/**
 * @Classname AppCollectionsService
 * @Author hongyu.guo
 * @Description 收藏相关接口
 * @Date 2021/12/17 17:42
 */
public interface AppCourseCollectionsService {

    /**
     * @Description 收藏题或取消题
     * @param: collectionDto
     * @return: void
     * @Author: hongyu.guo
     * @Date: 2021/12/18 8:41
     */
    void collectionCourse(AppCourseCollectionDto collectionDto);

    /**
     * @Description 收藏题列表
     * @param: collectionDto
     * @return: com.github.pagehelper.PageInfo<com.cgzd.common.account.vo.AppCourseCollectionVo>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 10:01
     */
    CollectionCommonVo selectPageList(AppCourseCollectionDto collectionDto);

    /**
     * @Description 收藏题详情
     * @param: collectionDto
     * @return: com.cgzd.knowledge.vo.SysQuestionBankVo
     * @Author: hongyu.guo
     * @Date: 2021/12/18 11:46
     */
    SysQuestionBankVo selectOneDetail(AppCourseCollectionDto collectionDto);

    /**
     * @Description 获取收藏状态
     * @param: collectionDto
     * @return: com.cgzd.common.account.vo.AppCollectionStatusVo
     * @Author: hongyu.guo
     * @Date: 2021/12/18 14:30
     */
    AppCollectionStatusVo getCourseStatus(AppCourseCollectionDto collectionDto);
}
