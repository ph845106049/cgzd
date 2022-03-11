package com.cgzd.common.account.dto.kts.backend.user.parent;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 用户管理-家长管理
 * 添加家长，关联的学生信息
 * @author wangnan
 * @create 2022/2/16
 */
@Data
public class ParentStudentInfo {
    @NotNull(message = "学生姓名不能为空")
    private String studentRealName;
    @NotNull(message = "学号不能为空")
    private String  studentNo;

    @NotNull(message = "学生身份证号不能为空")
    private  String studentIdCard;
    // 机构信息 学校、班级、年级
    @NotNull(message = "学生所属学校/班级/年级信息不能为空")
    private SchoolDto officeGradeClass;
}
