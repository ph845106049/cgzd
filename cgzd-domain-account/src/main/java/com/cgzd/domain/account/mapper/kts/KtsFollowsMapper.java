package com.cgzd.domain.account.mapper.kts;

import com.cgzd.domain.account.entity.kts.KtsFollows;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 关注 Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
@Mapper
public interface KtsFollowsMapper {

    /**
     * 插入关注
     * @param record 实体
     * @return 成功行数
     */
    int insert(KtsFollows record);

    /**
     * 动态插入关注
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(KtsFollows record);

    /**
     * 根据id更新关注
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(KtsFollows record);

    /**
     * 根据id统计关注数量
     * @param id 关注id
     * @return 关注数量
     */
    int count(Integer id);

    /**
     * 根据id查询关注
     * @param id 关注id
     * @return 关注信息
     */
    KtsFollows selectById(Integer id);

    /**
     * 查询关注
     * @param uuid 关注id
     * @param toId 被关注id
     * @return 关注信息
     */
    KtsFollows selectByUuidAndToId(@Param("uuid") Integer uuid, @Param("toId") Integer toId);


    int deleteById(Integer id);

    List<KtsFollows> selectByToId(@Param("toId") Integer toId);

    List<KtsFollows> selectByUuid(@Param("uuid") Integer uuid);
}
