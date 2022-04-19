package com.cgzd.domain.account.consumer;

import cn.hutool.core.exceptions.ExceptionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.Enum.PayEnum;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import com.cgzd.common.account.vo.AppUserBalanceVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.RedisService;
import com.cgzd.domain.account.constants.RedisConstants;
import com.cgzd.domain.account.entity.AppUserInfo;
import com.cgzd.domain.account.entity.SysAccountBalance;
import com.cgzd.domain.account.service.AccountService;
import com.cgzd.domain.account.service.ISysAccountBalanceService;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.feign.order.feign.OrderFeign;
import com.cgzd.order.common.dto.AppRechargeOrderUpdateDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.concurrent.TimeUnit;


/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName com.cgzd.account.consumer.AccoutBalanceMqConsumer
 * @Date 2022/03/31 15:40
 * @Description <用户余额充值结果处理MQ>
 * @Copyright <成功之道>
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "${topic.accountBalanceRechargeTopic}", consumerGroup = "${topic.accountBalanceRechargeGroup}")
public class AccoutBalanceMqConsumer implements RocketMQListener<String> {
    @Autowired
    private RedisService redisUtil;

    @Autowired
    private UniqueService uniqueService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private ISysAccountBalanceService sysAccountBalanceService;

    @Autowired
    private OrderFeign orderFeign;

    @Override
    @Transactional
    public void onMessage(String message) {
        log.info("用户余额充值结果处理MQ，消息内容，{}", message);
        String orderKey = null;
        try {
            SysAccountUserBalanceDTO userBalanceDTO = JSONObject.parseObject(message, SysAccountUserBalanceDTO.class);
            //检查必要参数是否为空
            if (null == userBalanceDTO || !checkPara(userBalanceDTO)) {
                log.error("消息内容不完整或者格式不正确，{}", message);
                throw new RuntimeException("消息内容不完整或者格式不正确");
            }
            orderKey = String.format(RedisConstants.CGZD_ACCOUNT_ORDER_STR,
                    userBalanceDTO.getOrderId());
            if (Objects.nonNull(redisUtil.getCacheObject(orderKey))) {
                log.error("用户当前已处理过余额充值订单，只能消费一次,重复消费订单，{},{}", orderKey, JSON.toJSONString(userBalanceDTO));
                return;
            }
            log.info("用户余额充值结果处理加锁：{}", orderKey);
            //0,消费加锁先
            Boolean setnx = redisUtil.setnx(orderKey, orderKey, 60L, TimeUnit.SECONDS);
            if (!setnx) {
                log.error("用户当前充值已经在处理同时只能有一笔充值，{}", message);
            }
            log.info("用户{}加锁成功", userBalanceDTO.getUserId());
            //获取用户
            BaseResponse<AppUserBalanceVo> userInfo = accountService.balanceByUserId(userBalanceDTO.getUserId());
            if (Objects.isNull(userInfo) || userInfo.getCode() != CodeConsEnum.SUCCESS_CODE.getCode()) {
                log.error("用户不存在，userid = {}", userBalanceDTO.getUserId());
                throw new RuntimeException("用户不存在，userid = " + userBalanceDTO.getUserId());
            }
            AppUserBalanceVo infoVo = userInfo.getData();
            log.info("获取用户成功：{},用户姓名：{},当前余额:{}", infoVo.getUserId(), infoVo.getUserName(), infoVo.getBalance());
            //1,消费支付结果
            //事务处理 //1.1,增加账户余额 1.2,增加流水
            if (userBalanceDTO.getPayStatus().equals(PayEnum.PAY_SUCCESS.getCode())) {
                //用户信息
                AppUserInfo appUserInfo = initAppUserInfo(infoVo, userBalanceDTO);
                //用户当前余额
                appUserInfo.setNowBlance(infoVo.getBalance());
                SysAccountBalance accountBalance = SysAccountBalance.initSysAccountBalance(userBalanceDTO,
                        infoVo.getUserId(), uniqueService.getSnowKey());
                accountBalance.setId(uniqueService.getSnowKey());
                accountBalance.setRemark("用户充值流水");
                log.info("更新用户余额:{},保存流水:{}", appUserInfo, accountBalance);
                sysAccountBalanceService.updateUserBalanceAndSaveAccountBalance(appUserInfo, accountBalance);
            } else {
                log.info("用户充值结果非成功状态，余额流水不做处理,{}", message);
            }
            //4,调用订单告知支付结果
            rechargeOrderStatus(userBalanceDTO);
            //防止重复消费存储已消费订单 ，24H
            redisUtil.setCacheObject(orderKey, orderKey, 24L, TimeUnit.HOURS);
        } catch (Exception e) {
            if (Objects.nonNull(orderKey)) {
                redisUtil.deleteObject(orderKey);
            }
            log.error("处理过程中出现异常，记录错误信息，{}", ExceptionUtil.getMessage(e));
            throw e;
        }
    }

    /**
     * 通知订单支付结果
     *
     * @param userBalanceDTO
     */
    private void rechargeOrderStatus(SysAccountUserBalanceDTO userBalanceDTO) {
        //4,调用订单告知支付结果
        AppRechargeOrderUpdateDto build = AppRechargeOrderUpdateDto.builder()
                .mainId(userBalanceDTO.getOrderId())
                .userId(userBalanceDTO.getUserId())
                .iosOrderId(userBalanceDTO.getIosOrderId())
                .payAmount(userBalanceDTO.getPayAmount()).payTime(userBalanceDTO.getPayTime())
                .payStatus(userBalanceDTO.getPayStatus()).build();
        log.info("调用订单告知支付结果:{}", build);
        orderFeign.rechargeOrderUpdate(build);
    }

    /**
     * 检查消息中必要的内容是否为空
     *
     * @param userBalanceDTO
     * @return
     */
    private boolean checkPara(SysAccountUserBalanceDTO userBalanceDTO) {
        if (null == userBalanceDTO.getUserId()
                || null == userBalanceDTO.getPayAmount()
                || null == userBalanceDTO.getOrderId()
                || null == userBalanceDTO.getPayStatus()
                || null == userBalanceDTO.getPayTime()
        ) {
            return false;
        }
        return true;
    }

    /**
     * 构建AppUserInfo
     *
     * @param appUserInfoVo
     * @param userBalanceDTO
     * @return
     */
    private AppUserInfo initAppUserInfo(AppUserBalanceVo appUserInfoVo, SysAccountUserBalanceDTO userBalanceDTO) {
        //充值金额+现有余额
        Long balance = appUserInfoVo.getBalance() + userBalanceDTO.getPayAmount();
        return AppUserInfo.builder().userId(appUserInfoVo.getUserId()).balance(balance).build();
    }
}
