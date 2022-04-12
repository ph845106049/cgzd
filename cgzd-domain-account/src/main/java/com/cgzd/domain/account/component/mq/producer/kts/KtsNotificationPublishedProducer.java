package com.cgzd.domain.account.component.mq.producer.kts;

import com.cgzd.domain.account.component.mq.AbstractRocketMqProducer;
import com.cgzd.domain.account.component.mq.producer.kts.message.KtsNotificationPublishedMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 教育心理云 通知发布
 * @author wangnan
 * @create 2022/4/12
 */
@Component
public class KtsNotificationPublishedProducer extends AbstractRocketMqProducer<KtsNotificationPublishedMessage> {
    @Value("${topic.ktsNotificationPublishedTopic}")
    private  String topic;

    @Override
    public String getTag() {
        return null;
    }

    @Override
    public String getTopic() {
        return topic;
    }
}
