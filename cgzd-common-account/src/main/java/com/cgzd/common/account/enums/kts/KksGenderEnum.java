package com.cgzd.common.account.enums.kts;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 教育心理云性别枚举值
 * @author wangnan
 * @create 2022/3/12
 */
@AllArgsConstructor
@Getter
public enum KksGenderEnum {
    UNKNOWN(0,"未知"),
    MEN(1,"男"),
    FEMALE(2,"女")
    ;
    private Integer code;
    private String desc;

    public static KksGenderEnum getByName(String name){
        if (StringUtils.isEmpty(name)) {
            return null;
        }
        for (KksGenderEnum gender : values()) {
            if (gender.getDesc().equals(name)) {
                return gender;
            }
        }
        return null;
    }
    public static KksGenderEnum getById(Integer code){
        if (Objects.isNull(code)) {
            return UNKNOWN;
        }
        for (KksGenderEnum gender : values()) {
            if (gender.getCode().equals(code)) {
                return gender;
            }
        }
        return UNKNOWN;
    }
}
