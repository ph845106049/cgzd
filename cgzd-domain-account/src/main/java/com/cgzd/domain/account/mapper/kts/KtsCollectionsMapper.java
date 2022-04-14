package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsFeignBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsSearchDto;
import com.cgzd.domain.account.entity.kts.KtsCollections;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 用户收藏 Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Mapper
public interface KtsCollectionsMapper {

    /**
     * 插入用户收藏
     * @param record 实体
     * @return 成功行数
     */
    int insert(KtsCollections record);

    /**
     * 动态插入用户收藏
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(KtsCollections record);

    /**
     * 根据id更新用户收藏
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(KtsCollections record);

    /**
     * 根据id统计用户收藏数量
     * @param id 用户收藏id
     * @return 用户收藏数量
     */
    int count(Integer id);

    /**
     * 根据id查询用户收藏
     * @param id 用户收藏id
     * @return 用户收藏信息
     */
    KtsCollections selectById(Integer id);


    /**
     * 查询是否收藏过
     */
    KtsCollections hasCollect(KtsCollectionsDto dto);

    List<KtsCollections> hasCollectBatch(KtsCollectionsFeignBatchDto dto);

    /**
     * 删除收藏
     */
    int deleteById(Integer id);

    /**
     * 查询收藏列表
     */
    List<KtsCollections> selectList(KtsCollectionsSearchDto dto);
}
