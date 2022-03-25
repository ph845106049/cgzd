package com.cgzd.common.account.dto.kts.backend.user.teacher;

import com.cgzd.common.account.dto.kts.backend.user.SearchBaseParam;
import lombok.Data;

import javax.validation.constraints.Null;

/**
 * @author dlkang
 * @create 2022/3/2 18:06
 * @description
 */
@Data
public class TeacherSearchParam extends SearchBaseParam {
//    private String officeTreePath;
    /**
     * 保存查询条件中 年级和班级
     */
    @Null(message = "不支持前端设置gradeWithClass参数")
    private Integer  gradeOrClass;
}