package com.cgzd.common.account.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname ReadEnum
 * @Author hongyu.guo
 * @Description 读取状态
 * @Date 2022/4/8 17:40
 */
@Getter
@AllArgsConstructor
public enum ReadEnum {

    READ(0,"未读"),
    UNREAD(1,"已读"),
    ;
    private int code;
    private String value;
}
