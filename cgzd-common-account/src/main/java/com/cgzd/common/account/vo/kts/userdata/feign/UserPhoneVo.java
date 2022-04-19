package com.cgzd.common.account.vo.kts.userdata.feign;

import lombok.Data;

/**
 * @author wangnan
 * @create 2022/3/14
 */
@Data
public class UserPhoneVo {
    /**
     * 用户id
     */
    private Integer id;

    /**
     * 电话号码 明文
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String phone;

}
