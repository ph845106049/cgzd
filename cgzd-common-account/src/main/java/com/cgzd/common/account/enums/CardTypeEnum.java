package com.cgzd.common.account.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author jinhui.yu
 * @Version v1.0
 * @ClassName com.cgzd.common.account.enums.CardTypeEnum
 * @Date 2021/12/8 11:28
 * @Description <证件类型>
 * @Copyright <成功之道>
 */
@Getter
@RequiredArgsConstructor
public enum CardTypeEnum {
    /**
     * 证件类型：0：身份证 1：其他 2:护照
     */
    CARD_TYPE_ID(0, "身份证"),
    CARD_TYPE_OTHER(1, "其他"),
    CARD_TYPE_PASSPORT(2, "护照")
   ;


    private final Integer code;
    private final String name;


    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CardTypeEnum eTypeEnum : values()) {
            if (eTypeEnum.getCode().equals(code)) {
                return eTypeEnum.getName();
            }
        }
        return null;
    }
}
