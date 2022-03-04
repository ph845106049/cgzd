package com.cgzd.common.account.enums.kts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author dlkang
 * @create 2022/3/3 10:46
 * @description 通用异常
 * 1000-2000 登录类
 * 2000-3000 用户模块
 */
@AllArgsConstructor
@Getter
public enum CommonErrorEnum {

    USER_NOT_FOUND(2000,"用户未找到"),
    ;

    private Integer code;
    private String msg;
}
