package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;

/**
 * @Classname UserFeedback
 * @Author hongyu.guo
 * @Description 意见反馈
 * @Date 2021/8/17 9:06
 */
@Data
@Accessors(chain = true)
public class AppFeedbackDto {

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 用户昵称
     */
    @NotBlank(message = "用户昵称不能为空")
    private String userName;

    /**
     * 用户手机号
     */
    @NotBlank(message = "用户手机号不能为空")
    @Pattern(regexp = "^(13[0-9]|14[579]|15[0-3,5-9]|16[6]|17[0135678]|18[0-9]|19[89])\\d{8}$", message = "手机号格式不正确")
    private String userPhone;

    /**
     * 反馈手机号
     */
    private String feedbackPhone;

    /**
     * 反馈类型（1-软件系统，2-内容反馈，3-其他）
     */
    @NotNull(message = "反馈类型不能为空")
    private Integer feedbackType;

    /**
     * 反馈消息
     */
    @NotBlank(message = "反馈消息不能为空")
    @Length(min = 1, max = 300, message = "笔记详情长度需要在{min}和{max}之间")
    private String feedbackMsg;

    /**
     * 图片地址
     */
    private String pictureUrl;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人-Id
     */
    private Long createUser;

    /**
     * 更新人-Id
     */
    private Long updateUser;

}
