package com.cgzd.domain.account.util;

import com.cgzd.common.Enum.dictionary.GenderTypeEnum;
import com.cgzd.common.account.enums.kts.KtsGenderTypeEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wangnan
 * @create 2022/2/12
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class KtsGenderUtil {
    private static Map<String, KtsGenderTypeEnum> genderMap = new HashMap<>();
    static {
        genderMap.put("男", KtsGenderTypeEnum.MAN);
        genderMap.put("女", KtsGenderTypeEnum.WOMAN);
    }

    /**
     * 通过中文性别名获的对应的枚举值
     * @param name
     * @param  defOther 不存在时  true 否返回 GenderTypeEnum.OTHER
     * @return
     */
    public static   KtsGenderTypeEnum getGenderByChineseName(String name,boolean defOther){
        if (defOther) {
            return genderMap.getOrDefault(StringUtils.trim(name), KtsGenderTypeEnum.OTHER);
        }
        return genderMap.get(StringUtils.trim(name));
    }
}
