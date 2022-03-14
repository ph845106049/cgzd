package com.cgzd.common.account.util.kts;

import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * @author wangnan
 * @create 2022/3/12
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TeacherUtil {
    private static final Map<String, String> identityChineseNameMap = new LinkedHashMap<>();
    private static final Set<String> identityNameSet = new HashSet<>();
    static {
        identityChineseNameMap.put("老师", KtsSourceEnum.TEACHER.getName());
        identityChineseNameMap.put("校长",KtsSourceEnum.PRINCIPAL.getName());

        identityNameSet.add(KtsSourceEnum.TEACHER.getName());
        identityNameSet.add(KtsSourceEnum.PRINCIPAL.getName());
    }
    public static boolean isTeachersIdentity(String identity){
        return identityNameSet.contains(identity);
    }

    public static Collection<String> getIdentityRange(){
        return new ArrayList<>(identityNameSet);
    }

}
