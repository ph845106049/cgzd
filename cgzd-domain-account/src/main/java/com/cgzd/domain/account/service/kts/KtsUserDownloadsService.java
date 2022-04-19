package com.cgzd.domain.account.service.kts;


import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsSearchDto;
import com.cgzd.common.account.vo.kts.user.KtsDownloadBatchVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsFeignItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsVo;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * <p>
 * 用户下载 服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
public interface KtsUserDownloadsService {

    /**
    * 根据id查询用户下载信息
    * @param id 用户下载id
    * @return KtsUserDownloads
    */
    KtsUserDownloadsVo getKtsUserDownloadsById(Integer id);

    /**
    * 创建用户下载
    * @param dto 创建dto
    */
    void store(KtsUserDownloadsDto dto);


    /**
    * 根据id删除用户下载
    * @param id 用户下载id
    */
    void deleteKtsUserDownloadsById(Integer id, Integer uuid);

    /**
     * 校验用户是否下载过
     */
    Boolean checkIfDownload(KtsUserDownloadsDto dto);

    PageInfo<KtsUserDownloadsItemVo> index(KtsUserDownloadsSearchDto dto);

    List<KtsUserDownloadsFeignItemVo> searchUserDownload(KtsUserDownloadsBatchDto dto);
}
