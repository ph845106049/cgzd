package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppCourseCollectionDto;
import com.cgzd.common.account.dto.AppProjectCollectionDto;
import com.cgzd.common.account.vo.AppCollectionStatusVo;
import com.cgzd.common.account.vo.AppCourseCollectionVo;
import com.cgzd.common.account.vo.AppProjectCollectionVo;
import com.cgzd.common.account.vo.CollectionCommonVo;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * @Classname AppProjectCollectionService
 * @Author hongyu.guo
 * @Description 项目收藏相关接口
 * @Date 2021/12/18 12:55
 */
public interface AppProjectCollectionService {

    /**
     * @Description 收藏项目或取消项目
     * @param: collectionDto
     * @return: void
     * @Author: hongyu.guo
     * @Date: 2021/12/18 13:28
     */
    void collectionProject(AppProjectCollectionDto collectionDto);

    /**
     * @Description 项目列表
     * @param: collectionDto
     * @return: com.github.pagehelper.PageInfo<com.cgzd.common.account.vo.AppProjectCollectionVo>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 14:52
     */
    CollectionCommonVo selectPageList(AppProjectCollectionDto collectionDto);

    /**
     * @Description 获取项目详情
     * @param: collectionDto
     * @return: com.cgzd.common.account.vo.AppProjectCollectionVo
     * @Author: hongyu.guo
     * @Date: 2021/12/18 15:11
     */
    void selectOneDetail(AppProjectCollectionDto collectionDto);

    /**
     * 获取收藏状态
     * @param collectionDto
     * @return
     */
    AppCollectionStatusVo getProjectStatus(AppProjectCollectionDto collectionDto);
}
