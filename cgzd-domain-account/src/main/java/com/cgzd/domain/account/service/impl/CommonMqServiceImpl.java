package com.cgzd.domain.account.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import com.cgzd.domain.account.entity.SysUserAgent;
import com.cgzd.domain.account.mapper.primary.SysUserAgentMapper;
import com.cgzd.domain.account.service.CommonMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class CommonMqServiceImpl implements CommonMqService {

    @Resource
    private SysUserAgentMapper sysUserAgentMapper;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Value("${topic.addTeachMessageTopic}")
    private String addTeachMessageTopic;

    @Value("${topic.accountBalanceConsumeTopic}")
    private String accountBalanceConsumeTopic;

    @Override
    public void sendOpenPermissionMsg(Long userId) {
        SysUserAgent user = sysUserAgentMapper.selectById(userId);
        JSONObject json = new JSONObject();
        // 消息类型 固定 6：系统权限开通
        json.put("type", 6);
        // 用户id
        json.put("userId", userId);
        // 用户类型 固定 5：代理商
        json.put("userType", 5);
        // 用户类型 固定 1：审核通过
        json.put("agentType", 1);
        // 用户名称
        json.put("userName", user.getUserName());
        // 用户手机号
        json.put("phone", user.getPhone());
        //密码 初始密码：手机号后6为加小写字母abc
        json.put("pass", user.getPhone().substring(5) + "abc");
        String jsonStr = json.toJSONString();
        log.info("create agent user, send open permission message, msg = {}", jsonStr);
        rocketMQTemplate.convertAndSend(addTeachMessageTopic, jsonStr);
    }

    /**
     *  异步用户余额消费成功发送成功消息
     */
    @Override
    @Async
    public void sendAccountBalanceConsumeMsg(SysAccountUserBalanceDTO dto) {
        log.info("用户余额消费成功发送成功消息sendAccountBalanceConsumeMsg{}", dto);
        rocketMQTemplate.convertAndSend(accountBalanceConsumeTopic, JSON.toJSONString(dto));
    }
}
