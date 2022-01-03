package com.cgzd.common.account.enums;

/**
 * 反馈类型枚举
 */
public enum AppFeedbackTypeEnum implements IEnum{
    SOFT_SYSTEM(1,"软件系统"),
    CONTENT_FEEDBACK(2,"内容反馈"),
    OTHER(3,"其他");

    private Integer code;
    private String msg;

    AppFeedbackTypeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public Integer getCode() {
        return null;
    }

    @Override
    public String getMsg() {
        return null;
    }
}
