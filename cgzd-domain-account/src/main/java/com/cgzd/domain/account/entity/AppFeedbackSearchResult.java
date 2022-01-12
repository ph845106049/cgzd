package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppFeedbackSearchResult {
    private Long id;
    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 反馈类型（1-软件系统，2-内容反馈，3-其他）
     */
    private Integer feedbackType;

    /**
     * 用户手机号
     */
    private LocalDateTime createTime;
}
