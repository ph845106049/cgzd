package com.cgzd.domain.account.service.impl;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.MeasurementUserDto;
import com.cgzd.common.account.enums.ReadEnum;
import com.cgzd.common.account.vo.MeasurementUserVo;
import com.cgzd.common.constant.redis.RedisConstant;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.market.pojo.dto.CustomerUserDto;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.RedisService;
import com.cgzd.domain.account.entity.AppPromotionRecord;
import com.cgzd.domain.account.mapper.primary.AppPromotionRecordMapper;
import com.cgzd.domain.account.service.AppPromotionRecordService;
import com.cgzd.feign.market.feign.MarketFeign;
import com.cgzd.message.dto.sms.SmsCodeDTO;
import com.cgzd.message.feign.MessageFeign;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Classname AppPromotionRecordServiceImpl
 * @Author hongyu.guo
 * @Description
 * @Date 2022/4/8 16:53
 */
@Service
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppPromotionRecordServiceImpl implements AppPromotionRecordService {

    private final AppPromotionRecordMapper recordMapper;

    private final MessageFeign messageFeign;

    private final MarketFeign marketFeign;

    private final RedisService redisUtil;

    /**
     * redis过期时间
     */
    private final Long OVERDUE = 60L;

    /**
     * 心里云
     */
    private static final String ONE = "1";

    /**
     * @Description 手机号发送
     * @param: phone
     * @return: void
     * @Author: hongyu.guo
     * @Date: 2022/4/11 9:58
     */
    @Override
    public void sendPhone(String phone) {
        // 简单校验手机号格式
        if (!phone.matches("^[1]\\d{10}$")) {
            throw new CgzdBaseException(CodeConsEnum.PHONE_NUM_FORMAT_ERROR);
        }
        // 生成验证码
        String code = this.generateCode(6);
        // 调用消息平台发送验证码
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setPhone(phone);
        smsCodeDTO.setCode(code);
        smsCodeDTO.setSendType(ONE);
        BaseResponse response = messageFeign.code(smsCodeDTO);
        if (Objects.nonNull(response) && response.getCode() == CodeCons.SUCCESS_CODE) {
            log.info("手机号发送验证码成功，codeDTO：{}", smsCodeDTO);
            // 验证码写入redis
            String key = String.format("%s%s", RedisConstant.LOGIN_VERIFICATION_CODE_KEY, phone);
            redisUtil.setCacheObject(key, code, OVERDUE, TimeUnit.SECONDS);
            return;
        }
        throw new CgzdBaseException(CodeConsEnum.SEND_CODE_ERROR);
    }

    /**
     * @param userDto
     * @Description 测评推广手机号注册
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.common.account.vo.MeasurementUserVo>
     * @Author: hongyu.guo
     * @Date: 2022/4/8 17:06
     */
    @Override
    public BaseResponse<MeasurementUserVo> getAppUser(MeasurementUserDto userDto) {
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setPhone(userDto.getPhone());
        smsCodeDTO.setCode(userDto.getCode());
        //短信验证码校验
        BaseResponse<Boolean> response = messageFeign.checkCode(smsCodeDTO);
        if (Objects.nonNull(response) && Boolean.FALSE.equals(response.getData())) {
            throw new CgzdBaseException(CodeConsEnum.CHECK_CODE_ERROR);
        }
        //调用market服务
        try {
            CustomerUserDto customerUserDto = CustomerUserDto.builder().phone(userDto.getPhone()).activityId(userDto.getActivityId())
                    .channelId(userDto.getChannelId()).businessType(userDto.getBusinessType()).build();
            BaseResponse<Map<String, String>> baseResponse = marketFeign.createMeasurementCustomer(customerUserDto);
            log.info("调用market服务，baseResponse：{}",baseResponse);
            if (Objects.nonNull(baseResponse) && !CollectionUtils.isEmpty(baseResponse.getData())) {
                MeasurementUserVo userVo = MeasurementUserVo.builder().appUser(baseResponse.getData().get("appUserId")).build();
                return BaseResponse.success(userVo);
            }
        } catch (Exception e) {
            log.error("调用market服务异常：{}", e);
        }
        return null;
    }

    /**
     * @Description 奖励弹窗提醒
     * @param: userDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.common.account.vo.MeasurementUserVo>
     * @Author: hongyu.guo
     * @Date: 2022/4/8 17:12
     */
    @Override
    public BaseResponse<MeasurementUserVo> getReward(MeasurementUserDto userDto) {
        //根据app用户Id查询该用户是否在本次活动奖励中，是前端进行弹窗
        AppPromotionRecord record = AppPromotionRecord.builder().appUserId(userDto.getAppUserId()).build();
        int count = recordMapper.selectByAppUserIdAndActivityId(record);
        return BaseResponse.success(MeasurementUserVo.builder().rewardFlag(count).build());
    }

    /**
     * @param userDto
     * @Description 关闭奖励弹窗触发，改变测评推广记录表状态为已读
     * @param: appUserId
     * @Author: hongyu.guo
     * @Date: 2022/4/8 17:27
     */
    @Override
    public void saveReadFlag(MeasurementUserDto userDto) {
        //通过appId修改数据更新测评推广记录的读取状态为已读
        userDto.setReadStatus(ReadEnum.UNREAD.getCode());
        AppPromotionRecord record = AppPromotionRecord.builder().appUserId(userDto.getAppUserId())
                .readStatus(ReadEnum.UNREAD.getCode()).updateTime(LocalDateTime.now()).build();
        recordMapper.updateByAppUserIdAndActivityId(record);
    }

    /**
     * 根据指定位数生成验证码
     *
     * @param j
     * @return
     */
    public String generateCode(int j) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < j; i++) {
            sb.append((int) (Math.random() * 9));
        }

        return sb.toString();
    }
}
