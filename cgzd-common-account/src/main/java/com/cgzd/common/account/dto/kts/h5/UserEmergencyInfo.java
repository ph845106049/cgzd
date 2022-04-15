package com.cgzd.common.account.dto.kts.h5;

import lombok.Data;

/**
 * @author dlkang
 * @create 2022/3/4 15:58
 * @description
 */
@Data
public class UserEmergencyInfo {

    /**
     * 电话
     */
    private String phone;
    /**
     * 姓名
     */
    private String realname;
    /**
     * 关系
     */
    private String relation;

}
