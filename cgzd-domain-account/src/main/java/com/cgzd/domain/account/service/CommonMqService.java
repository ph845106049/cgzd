package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;

/**
 * 发送mq服务类
 */
public interface CommonMqService {

    /**
     * 系统开通发送开通权限消息
     */
    void sendOpenPermissionMsg(Long userId);

    void sendAccountBalanceConsumeMsg(SysAccountUserBalanceDTO dto);
}
