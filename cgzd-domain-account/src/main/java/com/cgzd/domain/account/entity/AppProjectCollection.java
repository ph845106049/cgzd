package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @Classname AppCourseCollection
 * @Author hongyu.guo
 * @Description 项目收藏
 * @Date 2021/12/18 8:55
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppProjectCollection {


    private Long id;

    /**
     * 项目Id
     */
    private Long projectId;


    /**
     * 用户Id
     */
    private Long userId;


    /**
     * 收藏状态（1：收藏；2：取消收藏）
     */
    private Integer status;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目图片
     */
    private String projectImage;

    /**
     * 学习人数（已售基数）
     */
    private Long soldBase;

    /**
     * 项目描述
     */
    private String describe;

    private Long createUser;

    private Long updateUser;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
