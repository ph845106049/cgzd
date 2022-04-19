package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 测评推广记录表(AppPromotionRecord)实体类
 *
 * @author hongyu.guo
 * @since 2022-04-08 17:34:31
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppPromotionRecord implements Serializable {
    private static final long serialVersionUID = 716918173485390552L;
    
    private Long id;
    /**
     * 手机号
     */
    private String phone;
    /**
     * 用户Id
     */
    private Long appUserId;
    /**
     * 潜客Id
     */
    private Long customerId;
    /**
     * 活动Id
     */
    private Long activityId;
    /**
     * 渠道Id
     */
    private Long channelId;
    /**
     * 课程Id
     */
    private Long courseId;
    /**
     * 读取状态（0：未读；1：已读）
     */
    private Integer readStatus;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    /**
     * 创建人
     */
    private Long createUser;
    /**
     * 更新人
     */
    private Long updateUser;


}

