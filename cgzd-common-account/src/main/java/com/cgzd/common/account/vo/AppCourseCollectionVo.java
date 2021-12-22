package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @Classname AppCourseCollectionDto
 * @Author hongyu.guo
 * @Description app练习题收藏
 * @Date 2021/12/17 17:57
 */
@Data
public class AppCourseCollectionVo {

    @LongToString
    private Long id;

    /**
     * 收藏状态（1：收藏；2：取消收藏）
     */
    private Integer status;

    /**
     * 课次Id
     */
    @LongToString
    private Long courseId;

    /**
     * 题目Id
     */
    @LongToString
    private Long questionId;

    /**
     * 课次名称
     */
    private String courseName;

    /**
     * 题目名称
     */
    private String questionName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDateTime createTime;
}
