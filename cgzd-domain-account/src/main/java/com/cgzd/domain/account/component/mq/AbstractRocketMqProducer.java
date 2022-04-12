package com.cgzd.domain.account.component.mq;

import cn.hutool.json.JSONUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import javax.annotation.Resource;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/3/23
 */

public abstract class AbstractRocketMqProducer<E> {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Resource
    private RocketMQTemplate rocketMQTemplate;


    public SendResult syncSend(E payload) {
        return syncSend(payload, null, -1);
    }

    public SendResult syncSend(E payload, String messageKey){
        return syncSend(payload, messageKey, -1);
    }

    public SendResult syncSend(E payload, String messageKey, long timeoutMillis) {
        final String methodName = "同步发送MQ";
        MessageBuilder<E> eMessageBuilder = MessageBuilder.withPayload(payload);
        if (StringUtils.isNotEmpty(messageKey)) {
            eMessageBuilder.setHeader(RocketMQHeaders.KEYS, messageKey);
        }
        String topic = getTopic();
        String destination = topic;
        String tag = getTag();
        if (StringUtils.isNotBlank(tag)) {
            destination = format("%s:%s", topic, tag);
        }
        Message<E> message = eMessageBuilder.build();
        long sendTimeout = rocketMQTemplate.getProducer().getSendMsgTimeout();
        try {
            if (timeoutMillis > 0) {
                log.info("[{}] [超时时间采用参数指定的] [timeoutMillis:{}] [producerSendMsgTimeout:{}]", methodName, timeoutMillis, sendTimeout);
                sendTimeout = timeoutMillis;
            } else {
                log.info("[{}] [超时时间采用系统配置的的] [producerSendMsgTimeout:{}]", methodName, sendTimeout);
            }
            SendResult sendResult = rocketMQTemplate.syncSend(destination, message, sendTimeout);
            log.info("[{}] [完成] [sendResult:{}] [topic:{}] [tag:{}] [destination:{}] [messageKey:{}] [sendTimeout:{}][message:{}]",
                    methodName, sendResult,topic, tag, destination, messageKey, sendTimeout, JSONUtil.toJsonStr(payload));
            return sendResult;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [topic:%s] [tag:%s] [destination:%s] [messageKey:%s] [sendTimeout:%s] [message:%s]",
                    methodName, topic, tag, destination, messageKey, sendTimeout, JSONUtil.toJsonStr(message));
            log.error(errorMsg, e);
        }
        return null;
    }

    public abstract String getTag();

    public abstract String getTopic();
}
