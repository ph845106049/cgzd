package com.cgzd.common.account.dto.kts.backend.user.parent;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 用户管理-家长管理
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ParentAddParam {
    // 姓名
    @NotNull(message = "家长姓名不能为空")
    private String realName;

    //手机号
    @NotNull(message = "家长手机号不能为空")
    private String phone;

    //身份证号
    @NotNull(message = "家长身份证号不能为空")
    private  String idCard;

    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;
    // 所属区域
    private List<Integer>  regionCodes;
    // 头像
    private String avatar;

    @NotNull(message = "关系信息不能为空")
    private String relation;

    @Valid
    @NotNull(message = "关联学生信息不能为空")
    private ParentStudentInfo studentInfo;


}
