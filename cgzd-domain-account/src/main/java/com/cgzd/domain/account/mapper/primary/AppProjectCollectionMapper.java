package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.AppProjectCollectionDto;
import com.cgzd.domain.account.entity.AppProjectCollection;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname AppProjectCollectionMapper
 * @Author hongyu.guo
 * @Description 项目收藏相关接口
 * @Date 2021/12/18 12:56
 */
@Mapper
public interface AppProjectCollectionMapper {

    /**
     * 新增项目收藏数据
     * @param collection
     */
    void insert(AppProjectCollection collection);

    /**
     * 查询是否有该项目
     * @param collection
     * @return
     */
    AppProjectCollection selectOne(AppProjectCollection collection);

    /**
     * 修改项目收藏数据
     * @param collection
     */
    void update(AppProjectCollection collection);

    /**
     * 根据用户Id查询用户收藏的练习题
     * @param collectionDto
     * @return
     */
    List<AppProjectCollection> selectList(AppProjectCollectionDto collectionDto);

    /**
     * 查询当前项目是否已删除
     * @param collectionDto
     * @return
     */
    int selectOneByQuestionId(AppProjectCollectionDto collectionDto);

    /**
     * 查询当前项目是否已下架
     * @param collectionDto
     * @return
     */
    int selectTeachingProjectById(AppProjectCollectionDto collectionDto);

    /**
     * 求已收藏的总记录数
     * @param collectionDto
     * @return
     */
    int selectListCount(AppProjectCollectionDto collectionDto);
}
