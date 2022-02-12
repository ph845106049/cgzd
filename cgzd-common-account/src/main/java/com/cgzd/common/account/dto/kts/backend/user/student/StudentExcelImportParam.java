package com.cgzd.common.account.dto.kts.backend.user.student;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/12
 */
@Data
public class StudentExcelImportParam {
    // 姓名
    @NotNull(message = "姓名不能为空")
    private String realName;
    //性别
    private String gender;
    //手机号
    private String phone;
    //身份证号
    @NotNull(message = "身份证号不能为空")
    private String idCard;
    //生日
    @JsonFormat(pattern = "yyyyMMdd", timezone = "GMT+8")
    private Date birthday;
    //学号
    @NotNull(message = "学号不能为空")
    private String studentNo;
    @Valid
    @NotNull(message = "所属学校Id不能为空")
    private Integer schoolsId;
    //班级
    @NotNull(message = "班级名称不能为空")
    private  String  classesName;
    //年级
    @NotNull(message = "年级名称不能为空")
    private String gradesName;

}
