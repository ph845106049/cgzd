package com.cgzd.common.account.dto.kts.h5;

import lombok.Data;

import java.util.List;

/**
 * @author dlkang
 * @create 2022/3/4 15:50
 * @description
 */
@Data
public class UserEmergencyContact {

    private String uuid;
    /**
     * 姓名
     */
    private String realname;
    /**
     * 电话
     */
    private String phone;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 备注
     */
    private String note;
    /**
     * 地址
     */
    private String address;
    /**
     * 紧急联系信息
     */
    private String emergencyInfoStr;
    /**
     * 紧急联系信息
     */
    private List<UserEmergencyInfo> emergency_info;
}
