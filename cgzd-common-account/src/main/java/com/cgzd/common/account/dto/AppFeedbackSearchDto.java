package com.cgzd.common.account.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 用户反馈查询
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppFeedbackSearchDto {
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 反馈类型
     */
    private Integer feedfackType;
    /**
     * 每页条数
     */
    @NotNull(message = "每页展示数量不能为空")
    private Integer pageSize;
    /**
     * 当前页
     */
    @NotNull(message = "当前页不能为空")
    private Integer pageNum;
}
