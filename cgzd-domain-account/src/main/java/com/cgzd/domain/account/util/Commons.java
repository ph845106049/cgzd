package com.cgzd.domain.account.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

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
}
