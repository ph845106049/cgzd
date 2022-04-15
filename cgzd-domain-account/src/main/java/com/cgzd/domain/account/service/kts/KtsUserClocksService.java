package com.cgzd.domain.account.service.kts;

import com.cgzd.common.account.dto.kts.h5.KtsUserClocksDto;
import com.cgzd.common.account.vo.kts.user.KtsUserClocksVo;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-17
 */
public interface KtsUserClocksService {

    /**
    * 创建
    * @param dto 创建dto
    */
    void createKtsUserClocks(KtsUserClocksDto dto);

    KtsUserClocksVo getClocks(KtsUserClocksDto dto);
}
