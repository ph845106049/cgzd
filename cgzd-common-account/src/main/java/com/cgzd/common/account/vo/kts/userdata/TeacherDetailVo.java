package com.cgzd.common.account.vo.kts.userdata;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class TeacherDetailVo {

    private  Integer uuid;
    // 姓名
    private String realName;
    //性别
    private Integer  gender;
    //手机号
    private String phone;
    //身份证号
    private  String idCard;
    //生日
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;
    //学号
    // @JsonProperty("student_no")
    private String  studentNo;
    // 机构信息 学校、班级、年级
    private SchoolDto officeGradeClass;
    //所属区域  [110000,110100,110101]  北京市|市辖区|东城区
    private List<Integer>  regionCodes;
    // 头像
    private String avatar;
    //身份 老师 、校长
    private String identity;
}
