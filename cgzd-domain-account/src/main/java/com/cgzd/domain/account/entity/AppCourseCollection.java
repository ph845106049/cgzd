package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Classname AppCourseCollection
 * @Author hongyu.guo
 * @Description 练习题收藏
 * @Date 2021/12/18 8:55
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppCourseCollection {


    private Long id;

    /**
     * 课次Id
     */
    private Long courseId;

    /**
     * 题目Id
     */
    private Long questionId;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 课次名称
     */
    private String courseName;

    /**
     * 题目名称
     */
    private String questionName;


    /**
     * 收藏状态（1：收藏；2：取消收藏）
     */
    private Integer status;

    private Long createUser;

    private Long updateUser;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
