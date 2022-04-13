package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.MeasurementUserDto;
import com.cgzd.common.account.vo.MeasurementUserVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AppPromotionRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * @Classname AppPromotionRecordController
 * @Author hongyu.guo
 * @Description 测评推广
 * @Date 2022/4/8 16:51
 */
@RestController
@RequestMapping("/promotion")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RefreshScope
public class AppPromotionRecordController {

    private final AppPromotionRecordService recordService;

    /**
     * 活动结束时间
     */
    @Value("${activityEndDate}")
    private String activityEndDate;

    /**
     * @Description 判断活动是否已结束
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse
     * @Author: hongyu.guo
     * @Date: 2022/4/13 10:47
     */
    @GetMapping("/getActivityEndDate")
    public BaseResponse<Boolean> getActivityEndDate() {
        System.out.println(activityEndDate);
        LocalDate now = LocalDate.now();
        LocalDate parse = LocalDate.parse(activityEndDate);
        //false表示已结束
        boolean value = parse.isAfter(now);
        return BaseResponse.success(value);
    }


    /**
     * @Description
     * @return: 手机号发送
     * @Author: hongyu.guo
     * @Date: 2022/4/11 9:55
     */
    @GetMapping("/sendPhone/{phone}")
    public BaseResponse<?> sendPhone(@PathVariable(value = "phone") String phone) {
        recordService.sendPhone(phone);
        return BaseResponse.success();
    }


    /**
     * @Description 测评推广手机号注册(提交)
     * @param: userDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.common.account.vo.MeasurementUserVo>
     * @Author: hongyu.guo
     * @Date: 2022/4/8 16:49
     */
    @PostMapping("/getAppUser")
    public BaseResponse<MeasurementUserVo> getAppUser(@RequestBody @Validated(MeasurementUserDto.getAppUser.class) MeasurementUserDto userDto) {

        return recordService.getAppUser(userDto);

    }

    /**
     * @Description 奖励弹窗提醒
     * @param: userDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.common.account.vo.MeasurementUserVo>
     * @Author: hongyu.guo
     * @Date: 2022/4/8 17:07
     */
    @PostMapping("/getReward")
    public BaseResponse<MeasurementUserVo> getReward(@RequestBody @Validated(MeasurementUserDto.getReward.class) MeasurementUserDto userDto) {

        return recordService.getReward(userDto);

    }

    /**
     * 关闭奖励弹窗触发，改变测评推广记录表状态为已读
     *
     * @param userDto
     * @return
     */
    @PostMapping("/saveReadFlag")
    public BaseResponse<?> saveReadFlag(@RequestBody @Validated(MeasurementUserDto.getReward.class) MeasurementUserDto userDto) {
        recordService.saveReadFlag(userDto);
        return BaseResponse.success();

    }
}
