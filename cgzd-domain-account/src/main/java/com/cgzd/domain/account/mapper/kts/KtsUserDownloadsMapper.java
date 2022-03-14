package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsSearchDto;
import com.cgzd.domain.account.entity.kts.KtsUserDownloads;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 用户下载 Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Mapper
public interface KtsUserDownloadsMapper {

    /**
     * 插入用户下载
     * @param record 实体
     * @return 成功行数
     */
    int insert(KtsUserDownloads record);

    /**
     * 动态插入用户下载
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(KtsUserDownloads record);

    /**
     * 根据id更新用户下载
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(KtsUserDownloads record);

    /**
     * 根据id统计用户下载数量
     * @param id 用户下载id
     * @return 用户下载数量
     */
    int count(Integer id);

    /**
     * 根据id查询用户下载
     * @param id 用户下载id
     * @return 用户下载信息
     */
    KtsUserDownloads selectById(Integer id);

    /**
     * 用户是否下载过
     * @param dto
     * @return
     */
    KtsUserDownloads hasDownload(KtsUserDownloadsDto dto);

    List<KtsUserDownloads> hasDownloadBatch(KtsUserDownloadsBatchDto dto);

    /**
     * 根据id删除用户下载记录
     */
    int deleteById(Integer id);

    List<KtsUserDownloads> selectList(KtsUserDownloadsSearchDto dto);
}
