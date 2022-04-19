package com.cgzd.common.account.vo.kts.userdata;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ParentDetailVo {

    //家长uuid
    private Integer uuid;
    // 姓名
    private String realName;

    //手机号
    private String phone;

    //身份证号
    private  String idCard;

    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;
    // 所属区域
    private List<Integer>  regionCodes;
    // 头像
    private String avatar;

    // 关系信息
    private String relation;

    //关联学生信息
    private ParentStudentInfoVo studentInfo;

}
