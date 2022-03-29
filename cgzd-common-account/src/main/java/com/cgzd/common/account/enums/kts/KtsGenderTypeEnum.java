package com.cgzd.common.account.enums.kts;

import com.cgzd.common.base.Do.BaseEnum;

/**
 * @author wangnan
 * @create 2022/3/29
 */
public enum KtsGenderTypeEnum implements BaseEnum {
    MAN(1, "男"),
    WOMAN(0, "女"),
    OTHER(2, "未知");

    private final int code;
    private final String msg;

    private KtsGenderTypeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return this.code;
    }

    public String getValue() {
        return this.msg;
    }

    public String getMsg() {
        return this.msg;
    }
}
