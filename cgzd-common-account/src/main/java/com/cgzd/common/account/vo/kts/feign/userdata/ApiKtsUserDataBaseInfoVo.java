package com.cgzd.common.account.vo.kts.feign.userdata;

import lombok.Data;

/**
 * @author wangnan
 * @create 2022/2/9
 */
@Data
public class ApiKtsUserDataBaseInfoVo {
    private Integer uuid;
    // 昵称
    private String nickName ;
    // 真实姓名
    private String realName;
    // 头像地址
    private  String avatar ;
}
