package com.cgzd.common.account.enums.kts;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * @author wangnan
 * @create 2022/2/10
 */
@AllArgsConstructor
@Getter
public enum KtsKinsfolkRelationEnum {

    FATHER("father", "父亲"),
    MOTHER("mother", "母亲");

    private String name;
    private String desc;


    public static KtsKinsfolkRelationEnum getByName(String name){
        if (StringUtils.isEmpty(name)) {
            return null;
        }
        for (KtsKinsfolkRelationEnum relationEnum : values()) {
            if (relationEnum.getName().equals(name)) {
                return relationEnum;
            }
        }
        return null;
    }
}
