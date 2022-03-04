package com.cgzd.common.account.dto.kts.backend.user.teacher;

import lombok.Data;

/**
 * @author dlkang
 * @create 2022/3/2 18:06
 * @description
 */
@Data
public class TeacherSearchParam {
    /**
     * 所属区域
     */
    private String region;
    /**
     * 学校
     */
    private Integer school;
    /**
     * 年级
     */
    private Integer grade;
    /**
     * 班级
     */
    private Integer classes;
    /**
     * 关键词 名称/手机号
     */
    private String keyword;
}
