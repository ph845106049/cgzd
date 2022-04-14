package com.cgzd.common.account.enums.kts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangnan
 * @create 2022/2/10
 */
@AllArgsConstructor
@Getter
public enum KtsSourceEnum {

    CONSULTANT("consultant", "咨询师"),
    PARENT("parent", "家长"),
    PRINCIPAL("principal", "校长"),
    PSY_TEACHER("psyteacher", "心理老师"),
    STUDENT("student", "学生"),
    SUPERVISE("supervise", "督导"),
    TEACHER("teacher", "老师");
    private String name;
    private String desc;
}
