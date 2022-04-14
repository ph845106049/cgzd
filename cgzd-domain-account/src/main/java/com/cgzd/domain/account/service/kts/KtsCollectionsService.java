package com.cgzd.domain.account.service.kts;


import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsFeignBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsSearchDto;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsFeignItemVo;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsVo;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * <p>
 * 用户收藏 服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
public interface KtsCollectionsService {

    /**
     * 根据id查询用户收藏信息
     *
     * @param id 用户收藏id
     * @return KtsCollections
     */
    KtsCollectionsVo getKtsCollectionsById(Integer id);

    /**
     * 创建用户收藏
     *
     * @param dto 创建dto
     */
    void createKtsCollections(KtsCollectionsDto dto);

    /**
     * 取消收藏
     */
    void cancelCollect(KtsCollectionsDto dto);

    /**
     * 查询用户是否收藏
     */
    Boolean checkIfCollect(KtsCollectionsDto dto);

    List<KtsCollectionsFeignItemVo> searchUserCollect(KtsCollectionsFeignBatchDto dto);

    /**
     * 我的收藏
     */
    PageInfo<KtsCollectionsItemVo> myCollection(KtsCollectionsSearchDto dto);
}
