package com.cgzd.domain.account.mapper.kts;

import com.cgzd.domain.account.entity.kts.KtsUserClocks;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-17
 */
@Mapper
public interface KtsUserClocksMapper {

    /**
     * 插入
     * @param record 实体
     * @return 成功行数
     */
    int insert(KtsUserClocks record);

    /**
     * 动态插入
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(KtsUserClocks record);

    /**
     * 根据id更新
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(KtsUserClocks record);

    /**
     * 根据id统计数量
     * @param id id
     * @return 数量
     */
    int count(Integer id);

    /**
     * 根据id查询
     * @param id id
     * @return 信息
     */
    KtsUserClocks selectById(Integer id);

    /**
     * 查询对象点击列表
     */
    List<KtsUserClocks> selectByTargetIdAndType(@Param("targetType") String targetType, @Param("targetId") Integer targetId);
}
