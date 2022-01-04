package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户反馈信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppFeedbackInfoVo {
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
    private String feedbackType;

    /**
     * 反馈消息
     */
    private String feedbackMsg;

    /**
     * 图片地址
     */
    private String pictureUrl;
}
