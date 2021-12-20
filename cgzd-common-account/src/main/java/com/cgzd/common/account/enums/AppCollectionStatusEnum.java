package com.cgzd.common.account.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname AppCollectionStatusEnum
 * @Author hongyu.guo
 * @Description 收藏状态
 * @Date 2021/12/18 8:50
 */
@AllArgsConstructor
@Getter
public enum  AppCollectionStatusEnum {

    ALREADY_COLLECTED(1,"已收藏"),
    CANCEL_COLLECTED(2,"取消收藏"),

    ;
    private Integer code;
    private String msg;

}
