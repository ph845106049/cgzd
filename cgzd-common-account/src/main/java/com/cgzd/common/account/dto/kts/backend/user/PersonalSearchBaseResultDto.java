package com.cgzd.common.account.dto.kts.backend.user;

import lombok.Data;

import java.util.Date;

/**
 * @author wangnan
 * @create 2022/3/8
 */
@Data
public class PersonalSearchBaseResultDto {
    private Integer uuid;
    // 真实姓名
    private String realName;
    //手机号
    private String phone;
    //性别
    private Integer  gender;
    //身份证
    private String idCard;
    //所属区域
    private String regionTreeName;
    //备注
    private String  remark;
    //状态
    private Integer status;
    //创建时间
    private Date createTime;
}
