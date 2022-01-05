package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppFeedbackSearchVo {
    private String id;
    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 反馈类型（1-软件系统，2-内容反馈，3-其他）
     */
    private String feedbackType;

    /**
     * 用户手机号
     */
    private String createTime;
}
