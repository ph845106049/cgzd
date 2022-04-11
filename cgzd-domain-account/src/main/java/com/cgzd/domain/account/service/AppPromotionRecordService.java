package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.MeasurementUserDto;
import com.cgzd.common.account.vo.MeasurementUserVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;

/**
 * @Classname AppPromotionRecordService
 * @Author hongyu.guo
 * @Description
 * @Date 2022/4/8 16:52
 */
public interface AppPromotionRecordService {

    /**
     * 测评推广手机号注册
     * @return
     * @param userDto
     */
    BaseResponse<MeasurementUserVo> getAppUser(MeasurementUserDto userDto);

    /**
     * 奖励弹窗提醒
     * @param userDto
     * @return
     */
    BaseResponse<MeasurementUserVo> getReward(MeasurementUserDto userDto);

    /**
     * 关闭奖励弹窗触发，改变测评推广记录表状态为已读
     * @param userDto
     * @return
     */
    void saveReadFlag(MeasurementUserDto userDto);

    /**
     * 手机号发送
     * @param phone
     */
    void sendPhone(String phone);
}
