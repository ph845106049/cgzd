package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.AppCourseCollectionDto;
import com.cgzd.domain.account.entity.AppCourseCollection;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname AppCollectionsMapper
 * @Author hongyu.guo
 * @Description
 * @Date 2021/12/17 17:49
 */
@Mapper
public interface AppCourseCollectionsMapper {

    /**
     * 练习题收藏题
     * @param collection
     */
    void insert(AppCourseCollection collection);

    /**
     * 练习题取消收藏题
     * @param collection
     */
    void update(AppCourseCollection collection);

    /**
     * 查询当前课次下是否有该题
     * @param collection
     */
    AppCourseCollection selectOne(AppCourseCollection collection);

    /**
     * 根据用户Id查询用户收藏的练习题
     * @param collectionDto
     * @return
     */
    List<AppCourseCollection> selectList(AppCourseCollectionDto collectionDto);

    /**
     * 查询当前课次挂载的题是否删除
     * @param appCourseCollection
     * @return
     */
    int selectCourseLessonById(AppCourseCollection appCourseCollection);

    /**
     * 通过Id查询收藏题详情
     * @param collectionDto
     * @return
     */
    AppCourseCollection selectOneById(AppCourseCollectionDto collectionDto);

    /**
     * 求已收藏总记录数
     * @param collectionDto
     * @return
     */
    int selectListTotal(AppCourseCollectionDto collectionDto);
}
