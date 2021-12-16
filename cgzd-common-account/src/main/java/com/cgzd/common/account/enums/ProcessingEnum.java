package com.cgzd.common.account.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname ProcessingEnum
 * @Author hongyu.guo
 * @Description 系统反馈处理类型
 * @Date 2021/12/15 17:34
 */
@AllArgsConstructor
@Getter
public enum ProcessingEnum {

    NOT_DEAL_WITH(1,"未处理"),
    HAS_DEAL_WITH(2,"已处理"),
    ;
    private Integer code;
    private String msg;
}
