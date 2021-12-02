package com.cgzd.domain.account.consumer;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cgzd.domain.account.service.AccountService;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author jinhui.yu
 * @Version v1.0
 * @ClassName com.cgzd.account.consumer.AccoutMqConsumer
 * @Date 2021/11/17 14:29
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "${topic.updateAccountTopic}",consumerGroup = "${topic.updateAccountGroup}")
public class AccoutMqUpdateConsumer implements RocketMQListener<String> {

    @Autowired
    private AccountService accountService;

    @Override
    public void onMessage(String message) {
        log.info("AccoutMqUpdateConsumer.message.begin:{}",message);
        JSONObject jsonObject = JSONUtil.parseObj(message);
        BaseResponse baseResponse = accountService.updateSysUserMobile(jsonObject.getStr("mobile"),jsonObject.getStr("oldMobile"));
        log.info("编辑班主任-同步账号结果:{}",JSONUtil.toJsonStr(baseResponse));
        log.info("AccoutMqUpdateConsumer.message.end:{}",message);
    }

}
