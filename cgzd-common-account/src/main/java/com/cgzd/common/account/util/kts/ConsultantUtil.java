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
public class ConsultantUtil {
    private static final Set<String> identityNameSet = new HashSet<>();

    static {

        identityNameSet.add(KtsSourceEnum.CONSULTANT.getName());
    }

    public static boolean isConsultantIdentity(String identity) {
        return identityNameSet.contains(identity);
    }

    public static Collection<String> getIdentityRange() {
        return new ArrayList<>(identityNameSet);
    }

}
