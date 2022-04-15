package com.cgzd.domain.account.service.kts;


import com.cgzd.common.account.dto.kts.backend.KtsCollectionsFeignBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsSupportsDto;
import com.cgzd.common.account.dto.kts.backend.KtsSupportsFeignBatchDto;
import com.cgzd.common.account.vo.kts.user.KtsSupportsFeignItemVo;
import com.cgzd.common.account.vo.kts.user.KtsSupportsVo;

import java.util.List;

/**
 * <p>
 * 用户点赞 服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
public interface KtsSupportsService {

    /**
    * 根据id查询用户点赞信息
    * @param id 用户点赞id
    * @return KtsSupports
    */
    KtsSupportsVo getKtsSupportsById(Integer id);

    /**
    * 用户点赞
    */
    void createKtsSupports(KtsSupportsDto dto);

    /**
     * 取消点赞
     */
    void cancelSupport(KtsSupportsDto dto);

    /**
     * 查询用户是否点赞
     */
    Boolean checkIfSupport(KtsSupportsDto dto);

    List<KtsSupportsFeignItemVo> searchUserSupport(KtsSupportsFeignBatchDto dto);
}
