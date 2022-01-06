package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 反馈详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppFeedbackDetail {
    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户手机号
     */
    private String userPhone;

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
}
