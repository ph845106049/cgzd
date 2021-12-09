package com.cgzd.domain.account.consumer;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.util.ruoyi.RuoYiSecurityUtils;
import com.cgzd.domain.account.entity.SysUserInfo;
import com.cgzd.domain.account.service.AccountService;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Date;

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
@RocketMQMessageListener(topic = "${topic.addAccountTopic}",consumerGroup = "${topic.addAccountGroup}")
public class AccoutMqAddConsumer implements RocketMQListener<String> {

    @Autowired
    private AccountService accountService;

    @Override
    public void onMessage(String message) {
        log.info("AccoutMqAddConsumer.message.begin:{}",message);
        SysUserInfo sysUserInfo = getUserInfo(message);
        BaseResponse baseResponse = accountService.addUserInfo(sysUserInfo);
        log.info("添加班主任-同步账号结果:{}",JSONUtil.toJsonStr(baseResponse));
        log.info("AccoutMqAddConsumer.message.end:{}",message);
    }

    /**
     * 根据消息体转换接收对象
     * @param message
     * @return
     */
    public SysUserInfo getUserInfo(String message){
        if(ObjectUtil.isEmpty(message)){
            return null;
        }
        JSONObject jsonObject = JSONUtil.parseObj(message);
        SysUserInfo sysUserInfo = new SysUserInfo();
        sysUserInfo.setDeptId(100L);
        sysUserInfo.setNickName(jsonObject.getStr("name"));
        sysUserInfo.setUserName(jsonObject.getStr("mobile"));
        sysUserInfo.setEmail(jsonObject.getStr("email"));
        sysUserInfo.setPhonenumber(jsonObject.getStr("mobile"));
        sysUserInfo.setSex(String.valueOf(jsonObject.getInt("sex")+1));
        sysUserInfo.setAvatar(jsonObject.getStr("headUrl"));
        //初始化密码
        sysUserInfo.setPassword(RuoYiSecurityUtils.encryptPassword("123456"));
        sysUserInfo.setCreateBy("admin");

        sysUserInfo.setCreateTime(new Date());
        sysUserInfo.setRemark("添加班主任自动注册账号");
        return sysUserInfo;
    }
}
