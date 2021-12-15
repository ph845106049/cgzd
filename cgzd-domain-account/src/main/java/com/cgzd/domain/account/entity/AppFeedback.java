package com.cgzd.domain.account.entity;

import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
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
public class AppFeedback {

    private Long id;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户手机号
     */
    private String userPhone;

    /**
     * 反馈手机号
     */
    private String feedbackPhone;

    /**
     * 反馈类型（1-软件系统，2-内容反馈，3-其他）
     */
    private Integer feedbackType;

    /**
     * 反馈消息
     */
    private String feedbackMsg;

    /**
     * 图片地址
     */
    private String pictureUrl;

    /**
     * 处理类型（1：未处理；2：已处理；）
     */
    private Integer processingResult;

    /**
     * 处理结果
     */
    private String processingMsg;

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
