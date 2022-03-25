package com.cgzd.domain.account.consumer;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.constant.redis.RedisConstant;
import com.cgzd.common.util.RedisService;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author cgzd
 * @version 1.0
 * @ClassName: AccountMqKtsUserDataStatus
 * @description: 收到禁用存放redis
 * @date 2022/3/24 13:48
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "${topic.ktsUserDataStatusEventDisabled}",consumerGroup = "${topic.ktsUserDataStatusEventDisabledGroup}")
public class AccountMqKtsUserDataDisabledStatus implements RocketMQListener<String> {

    @Autowired
    private RedisService redisUtil;

    @Override
    public void onMessage(String msg) {
        log.info("AccountMqKtsUserDataDisabledStatus 消息发送处理消息 onMessage - msg : {}", msg);
        JSONArray objects = JSONArray.parseArray(msg);
        List<KtsUserData> userData = objects.toJavaList(KtsUserData.class);
        userData.forEach(item->{
            String key = String.format("%s%s", RedisConstant.EDUXLY_USER_STATUS, item.getUserId());
//            //暂时解决写死 后面洋波做对应调整
//            String key = String.format("%s%s", "EDUXLY_USER_STATUS", item.getUserId());
            redisUtil.setCacheObject(key,item.getUserId());
        });

    }
}