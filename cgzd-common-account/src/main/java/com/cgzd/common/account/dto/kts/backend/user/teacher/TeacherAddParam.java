package com.cgzd.common.account.dto.kts.backend.user.teacher;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class TeacherAddParam {
    // 姓名
    @NotNull(message = "姓名不能为空")
    private String realName;
    //性别
    @NotNull(message = "性别不能为空")
    private Integer  gender;
    //手机号
    private String phone;
    //身份证号
    @NotNull(message = "身份证号不能为空")
    private  String idCard;
    //生日
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;

    @Valid
    @NotNull(message = "所属学校/班级/年级信息不能为空")
    // 机构信息 学校、班级、年级
    //@JsonProperty("office_grade_class")
    private SchoolDto officeGradeClass;
    //所属区域  [110000,110100,110101]  北京市|市辖区|东城区
//    @JsonProperty("region_code")
    @NotNull(message = "所属区域不能为空")
    @Size(message = "所属区域信息不确认" ,min = 3,max = 3)
    private List<Integer>  regionCodes;
    // 头像
    private String avatar;

    @NotNull(message = "未指定身份")
    private String identity;
}
