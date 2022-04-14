package com.cgzd.domain.account.mapper.kts;

import com.cgzd.domain.account.entity.kts.KtsHitRecords;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户点击记录 Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-18
 */
@Mapper
public interface KtsHitRecordsMapper {

    /**
     * 插入用户点击记录
     * @param record 实体
     * @return 成功行数
     */
    int insert(KtsHitRecords record);

    /**
     * 动态插入用户点击记录
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(KtsHitRecords record);

    /**
     * 根据id更新用户点击记录
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(KtsHitRecords record);

    /**
     * 根据id统计用户点击记录数量
     * @param id 用户点击记录id
     * @return 用户点击记录数量
     */
    int count(Integer id);

    /**
     * 根据id查询用户点击记录
     * @param id 用户点击记录id
     * @return 用户点击记录信息
     */
    KtsHitRecords selectById(Integer id);


}
