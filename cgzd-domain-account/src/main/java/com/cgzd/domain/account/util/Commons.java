package com.cgzd.domain.account.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @author wangnan
 * @create 2022/3/8
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Commons {

    public static boolean isAllEmpty(Object... objs) {
        if (objs == null) {
            return true;
        }
        for (Object o : objs) {
            if (o != null) {
                return false;
            }
        }
        return true;
    }

    public static boolean isAnyNotEmpty(Object... objs) {
        return !isAllEmpty(objs);
    }

    public static boolean isAnyEmpty(Object... objs) {
        return !isAllNotEmpty(objs);
    }
    public static boolean isAllNotEmpty(Object... objs) {
        if (objs == null) {
            return false;
        }
        for (Object o : objs) {
            if (o == null) {
                return false;
            }
        }
        return true;
    }

    /**
     *
     * @param value
     * @return 当参数为空时，返回一个"[]“字符串 否则直接返回参数值
     */
    public static String getEmptyJsonArrayStrWhenValueIsEmpty(String value){
        if (StringUtils.isEmpty(value)) {
            return "[]";
        }
        return value;
    }
}
