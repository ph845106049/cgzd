package com.cgzd.common.account.dto.kts.h5;

import lombok.Data;

import java.util.List;

/**
 * @author dlkang
 * @create 2022/3/4 15:50
 * @description
 */
@Data
public class UserEmergencyContactDto {

    private String uuid;
    private UserInfo userInfo;
    /**
     * 备注
     */
    private String note;
    /**
     * 紧急联系信息
     */
    private String emergencyInfoStr;
    /**
     * 紧急联系信息
     */
    private List<UserEmergencyInfo> emergency_info;

    @Data
    public static class UserInfo{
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
         * 地址
         */
        private String address;
    }
}
