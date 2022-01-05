package com.cgzd.domain.account.service;

/**
 * 发送mq服务类
 */
public interface CommonMqService {

    /**
     * 系统个开通发送开通权限消息
     */
    void sendOpenPermissionMsg(Long userId);

}
