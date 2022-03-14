package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.kts.backend.KtsSupportsDto;
import com.cgzd.common.account.dto.kts.backend.KtsSupportsFeignBatchDto;
import com.cgzd.domain.account.entity.kts.KtsSupports;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 用户点赞 Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Mapper
public interface KtsSupportsMapper {

    /**
     * 插入用户点赞
     * @param record 实体
     * @return 成功行数
     */
    int insert(KtsSupports record);

    /**
     * 动态插入用户点赞
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(KtsSupports record);

    /**
     * 根据id更新用户点赞
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(KtsSupports record);

    /**
     * 根据id统计用户点赞数量
     * @param id 用户点赞id
     * @return 用户点赞数量
     */
    int count(Integer id);

    /**
     * 根据id查询用户点赞
     * @param id 用户点赞id
     * @return 用户点赞信息
     */
    KtsSupports selectById(Integer id);


    /**
     * 查询是否点赞过
     * @param dto
     * @return
     */
    KtsSupports hasSupport(KtsSupportsDto dto);

    /**
     * 取消点赞
     * @param id id
     */
    int deleteById(Integer id);

    List<KtsSupports> hasSupportBatch(KtsSupportsFeignBatchDto dto);
}
