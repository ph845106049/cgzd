package com.cgzd.common.account.enums;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

public interface IEnum {
    Integer getCode();
    String getMsg();

    /**
     * 根据枚举类class和code获得枚举实例
     * @param eClass
     * @param code
     * @param <T>
     * @return
     */
    static <T extends IEnum> T valueOf(Class<T> eClass,Integer code){
        Optional<? extends IEnum> anEnum = Arrays.stream(eClass.getEnumConstants()).filter(e -> {
            return Objects.equals(e.getCode(), code);
        }).findFirst();
        return (T)anEnum.orElseThrow(() -> new IllegalStateException("没有查到 code = [" + code + "]的枚举"));
    }
}
