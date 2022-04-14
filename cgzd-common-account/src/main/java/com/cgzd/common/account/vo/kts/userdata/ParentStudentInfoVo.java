package com.cgzd.common.account.vo.kts.userdata;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户管理-家长管理
 * 添加家长，关联的学生信息
 * @author wangnan
 * @create 2022/2/16
 */
@Data
public class ParentStudentInfoVo {
    //学生姓名
    private String studentRealName;
   // 学号
    private String  studentNo;
    // 学生身份证号
    private  String studentIdCard;
    // 机构信息 学校、班级、年级
    private SchoolDto officeGradeClass;
}
