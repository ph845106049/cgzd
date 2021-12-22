package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Classname AppCourseCollectionDto
 * @Author hongyu.guo
 * @Description app练习题收藏
 * @Date 2021/12/17 17:57
 */
@Data
@Accessors(chain = true)
public class AppCourseCollectionDto {

    private Long id;

    /**
     * 收藏状态（1：收藏；2：取消收藏）
     */
    @NotNull(message = "收藏状态不能为空")
    private Integer status;

    /**
     * 课次Id
     */
    @NotNull(message = "课次Id不能为空")
    private Long courseId;

    /**
     * 题目Id
     */
    @NotNull(message = "题目Id不能为空")
    private Long questionId;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 当前页
     */
    private Integer pageNum;

    /**
     * 分页单位
     */
    private Integer pageSize;

    /**
     * 1:查询所有收藏状态(第一次进入列表)；2：只查询已收藏的；
     */
    private Integer flag;

    /**
     * 收藏状态列表
     */
    private List<Integer> statusList;

    /**
     * 取消收藏总个数
     */
    private Integer cancelCount;

}
