package com.cgzd.common.account.dto.kts.backend;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class SchoolDto {
    public static  interface MarkSchoolStudent {}
    //学校
    @NotNull(message = "学校id不能为空")
    private Integer schools;
    //班级
    @NotNull(message = "班级id不能为空",groups = MarkSchoolStudent.class )
    private  Integer  classes;
    //年级
    @NotNull(message = "年级id不能为空",groups = MarkSchoolStudent.class)
    private Integer grades;

}
