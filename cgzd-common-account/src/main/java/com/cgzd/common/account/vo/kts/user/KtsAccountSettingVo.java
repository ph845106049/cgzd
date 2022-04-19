package com.cgzd.common.account.vo.kts.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @author wangnan
 * @create 2022/3/17
 */
@Data
public class KtsAccountSettingVo {
    private String userName;
    private String phone;
    private String email;
    // 姓名
    private String realName;
    //性别
    private Integer  gender;

    //身份证号
    private  String idCard;
    //生日
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;

    // 头像
    private String avatar;
}
