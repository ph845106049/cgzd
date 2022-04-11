package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Classname MeasurementUserVo
 * @Author hongyu.guo
 * @Description 测评推广用户信息
 * @Date 2022/4/8 16:38
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MeasurementUserVo {

    /**
     * 用户Id
     */
    private String appUser;


    /**
     * 是否弹窗（0：弹窗；1：不弹）
     */
    private Integer rewardFlag;
}
