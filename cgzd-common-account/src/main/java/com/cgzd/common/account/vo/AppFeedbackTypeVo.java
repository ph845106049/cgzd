package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户反馈类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppFeedbackTypeVo {
    private Integer id;
    private String feedbackType;
}
