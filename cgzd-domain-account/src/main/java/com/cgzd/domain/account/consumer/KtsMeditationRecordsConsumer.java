package com.cgzd.domain.account.consumer;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.domain.account.entity.kts.KtsUserMeditationRecords;
import com.cgzd.domain.account.mapper.kts.KtsUserMeditationRecordsMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 冥想历史记录
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "${topic.ktsUserMeditationRecordsTopic}", consumerGroup = "${topic.ktsUserMeditationRecordsGroup}")
public class KtsMeditationRecordsConsumer implements RocketMQListener<String> {

    @Resource
    private KtsUserMeditationRecordsMapper ktsUserMeditationRecordsMapper;

    @Override
    public void onMessage(String message) {
        // TODO 幂等处理
        log.info("消费用户查看冥想历史记录-start，message = {}", message);
        JSONObject json = JSONObject.parseObject(message);
        Integer userId = json.getInteger("userId");
        Integer targetId = json.getInteger("targetId");
        String targetType = json.getString("targetType");
        if (userId == null || targetId == null || StringUtils.isEmpty(targetType)) {
            log.info("消费用户查看冥想历史记录-参数不全，message = {}", message);
            return;
        }
        KtsUserMeditationRecords records = ktsUserMeditationRecordsMapper.selectByUserIdAndTargetId(userId, targetId, targetType);
        if (records == null) {
            KtsUserMeditationRecords mr = new KtsUserMeditationRecords();
            LocalDateTime now = LocalDateTime.now();
            mr.setTargetId(targetId).setTargetType(targetType).setUuid(userId).setCreatedAt(now).setUpdatedAt(now);
            ktsUserMeditationRecordsMapper.insertSelective(mr);
        }
        log.info("消费用户查看冥想历史记录-end，message = {}", message);
    }

}
