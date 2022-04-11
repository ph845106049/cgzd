package com.cgzd.common.account.dto;

import com.cgzd.common.account.enums.ReadEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Objects;

/**
 * @Classname MeasurementUserDto
 * @Author hongyu.guo
 * @Description 测评推广用户信息
 * @Date 2022/4/8 16:41
 */
@Data
public class MeasurementUserDto {

    public interface getReward{}
    public interface getAppUser{}

    /**
     * 手机号
     */
    @NotBlank(message = "手机号 不能为空!",groups = getAppUser.class)
    @Pattern(regexp = "^[1]\\d{10}$", message = "手机号格式错误",groups = getAppUser.class)
    private String phone;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码 不能为空!",groups = getAppUser.class)
    private String code;

    /**
     * 活动Id
     */
    @NotNull(message = "活动Id不能为空",groups = {getAppUser.class,getReward.class})
    private Long activityId;

    /**
     * 渠道Id
     */
    @NotNull(message = "渠道Id不能为空",groups = getAppUser.class)
    private Long channelId;

    /**
     * 用户Id
     */
    @NotNull(message = "用户Id不能为空",groups = getReward.class)
    private Long appUserId;

    /**
     * 读取状态
     * @see ReadEnum
     */
    private Integer readStatus;

    /**
     * 商机类型
     * @see CustomerBusinessTypeEnum
     */
    @NotNull(message = "商机类型不能为空",groups = getAppUser.class)
    private Integer businessType;

    /**
     * 商机类型
     */
    @Getter
    @AllArgsConstructor
    public enum CustomerBusinessTypeEnum {
        CUSTOMER_BUSINESS_TYPE_C_CLIENT(1, "C端商机类型"),
        CUSTOMER_BUSINESS_TYPE_B_CLIENT(2, "B端商机类型");
        private Integer code;
        private String name;
    }
}
