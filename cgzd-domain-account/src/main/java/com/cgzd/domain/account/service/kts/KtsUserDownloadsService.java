package com.cgzd.domain.account.service.kts;


import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsVo;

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
    void createKtsUserDownloads(KtsUserDownloadsDto dto);

    /**
    * 更新用户下载
    * @param dto 封信dto
    */
    void updateKtsUserDownloads(KtsUserDownloadsDto dto);

    /**
    * 根据id删除用户下载
    * @param id 用户下载id
    */
    void deleteKtsUserDownloadsById(Integer id);

}
