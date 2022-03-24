package com.cgzd.domain.account.consumer;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.KtsHitRecordsMsg;
import com.cgzd.domain.account.entity.kts.KtsHitRecords;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.mapper.kts.KtsHitRecordsMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import lombok.extern.slf4j.Slf4j;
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
@RocketMQMessageListener(topic = "${topic.ktsHitRecordsTopic}", consumerGroup = "${topic.ktsHitRecordsGroup}")
public class KtsHitRecordsConsumer implements RocketMQListener<String> {

    @Resource
    private KtsHitRecordsMapper ktsHitRecordsMapper;
    @Resource
    private KtsUserDataService ktsUserDataService;

    @Override
    public void onMessage(String message) {
        log.info("消费用户点击记录-start，message = {}", message);
        KtsHitRecordsMsg msg = JSONObject.parseObject(message, KtsHitRecordsMsg.class);
        Integer uuid = msg.getUuid();
        // 查询用户信息
        KtsUserData user = ktsUserDataService.getUserDataByUserIdWithSource(uuid);
        if (user == null) {
            log.info("消费用户点击记录-未识别的用户id：" + uuid);
            return;
        }
        // 根据用户id查询用户信息
        KtsHitRecords records = KtsHitRecords.builder()
                .uuid(uuid)
                .userRegionCode(user.getRegionCode())
                .userRegionName(null)
                .userRegionTreePath(user.getRegionTreePath())
                .userRegionTreeName(user.getRegionTreeName())
                .officeId(user.getOfficeId())
                .officeTreePath(user.getOfficeTreePath())
                .source(user.getSource())

                .targetId(msg.getTargetId())
                .targetType(msg.getTargetType())
                .targetTitle(msg.getTargetTitle())
                .targetSubId(msg.getTargetSubId())
                .targetSubType(msg.getTargetSubType())
                .targetPublishedAt(msg.getTargetPublishedAt())
                .targetPublishedBy(msg.getTargetPublishedBy())

                .agent(msg.getAgent())
                .ip(msg.getIp())
                .createdAt(LocalDateTime.now())
                .build();
        ktsHitRecordsMapper.insertSelective(records);
        log.info("消费用户点击记录-end，message = {}", message);
    }


}
