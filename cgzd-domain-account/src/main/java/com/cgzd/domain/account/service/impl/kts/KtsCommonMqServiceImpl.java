package com.cgzd.domain.account.service.impl.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.domain.account.service.kts.KtsCommonMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class KtsCommonMqServiceImpl implements KtsCommonMqService {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Value("${topic.ktsSupportTopic}")
    private String supportTopic;
    @Value("${topic.ktsCollectTopic}")
    private String collectTopic;

    @Override
    public void sendSupportMsg(Msg msg) {
        String msgStr = JSONObject.toJSONString(msg);
        log.info("发送点赞mq消息，msg = {}", msgStr);
        rocketMQTemplate.convertAndSend(supportTopic, msgStr);
    }

    @Override
    public void sendCollectMsg(Msg msg) {
        String msgStr = JSONObject.toJSONString(msg);
        log.info("发送收藏mq消息，msg = {}", msgStr);
        rocketMQTemplate.convertAndSend(collectTopic, msgStr);
    }

    @Override
    public void sendHitMsg() {

    }
}
