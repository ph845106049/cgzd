package com.cgzd.common.account.util.kts;

import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * @author wangnan
 * @create 2022/3/12
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PsyTeacherUtil {
    private static final Set<String> identityNameSet = new HashSet<>();

    static {

        identityNameSet.add(KtsSourceEnum.PSY_TEACHER.getName());
    }

    public static boolean isPsyTeacherIdentity(String identity) {
        return identityNameSet.contains(identity);
    }

    public static Collection<String> getIdentityRange() {
        return new ArrayList<>(identityNameSet);
    }

}
