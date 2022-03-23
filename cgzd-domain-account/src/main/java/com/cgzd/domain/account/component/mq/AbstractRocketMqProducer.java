package com.cgzd.domain.account.component.mq;

import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author wangnan
 * @create 2022/3/23
 */


public abstract  class AbstractRocketMqProducer<E> {
    protected  Logger log = LoggerFactory.getLogger(this.getClass());
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     *
     * @param payload
     * @param tag
     * @param messageKey
     */
    protected void send(String topic ,E payload,String tag,String messageKey){
        Map<String, Object> header = new HashMap<>();
        if (StringUtils.isNotEmpty(messageKey)) {
            header.put(RocketMQHeaders.KEYS, messageKey);
        }
        String destination=topic;
        if (StringUtils.isNotBlank(tag)) {
            String.format("%s:%s", topic, tag);
        }
        rocketMQTemplate.convertAndSend(destination, payload,header);
    }

    public SendResult syncSend(E payload){
        return syncSend(payload,null);
    }
    public SendResult syncSend(E payload,String messageKey){
        MessageBuilder<E> eMessageBuilder = MessageBuilder.withPayload(payload);
        if (StringUtils.isNotEmpty(messageKey)) {
            eMessageBuilder.setHeader(RocketMQHeaders.KEYS,messageKey);
        }
        String topic = getTopic();
        String destination = topic;
        String tag = getTag();
        if (StringUtils.isNotBlank(tag)) {
            String.format("%s:%s", topic, tag);
        }
        Message<E> message = eMessageBuilder.build();
        SendResult sendResult = rocketMQTemplate.syncSend(destination, message);
        return sendResult;
    }
    public abstract String getTag();
    public abstract String getTopic();
}
