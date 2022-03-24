package com.cgzd.domain.account.component.mq.producer.kts;

import com.cgzd.domain.account.component.mq.AbstractRocketMqProducer;
import com.cgzd.domain.account.component.mq.producer.kts.message.UserDataEventStatusDisabledMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * @author wangnan
 * @create 2022/3/23
 */
@Component
public class KtsUserDataEventStatusDisabledProducer extends AbstractRocketMqProducer<Collection<UserDataEventStatusDisabledMessage>> {
    @Value("${topic.ktsUserDataStatusEventDisabled}")
    private String topic;

    @Override
    public String getTag() {
        return null;
    }

    @Override
    public String getTopic() {

        return topic;
    }

}
