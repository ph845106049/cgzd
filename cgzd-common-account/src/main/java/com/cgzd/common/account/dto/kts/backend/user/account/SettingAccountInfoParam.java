package com.cgzd.common.account.dto.kts.backend.user.account;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author wangnan
 * @create 2022/3/16
 */
@Data
public class SettingAccountInfoParam {

    private String phone;
    private String email;
    // 姓名
    @NotNull(message = "真实姓名不能为空")
    private String realName;
    //性别
    @NotNull(message = "性别不能为空")
    private Integer  gender;

    //身份证号
    private  String idCard;
    //生日
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;

    // 头像
    private String avatar;
}
