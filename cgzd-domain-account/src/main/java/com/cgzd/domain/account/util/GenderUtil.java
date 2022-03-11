package com.cgzd.domain.account.util;

import com.cgzd.common.Enum.dictionary.GenderTypeEnum;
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
public class GenderUtil {
    private static Map<String, GenderTypeEnum> genderMap = new HashMap<>();
    static {
        genderMap.put("男", GenderTypeEnum.MAN);
        genderMap.put("女", GenderTypeEnum.WOMAN);
    }

    /**
     * 通过中文性别名获的对应的枚举值
     * @param name
     * @param  defOther 不存在时  true 否返回 GenderTypeEnum.OTHER
     * @return
     */
    public static   GenderTypeEnum getGenderByChineseName(String name,boolean defOther){
        if (defOther) {
            return genderMap.getOrDefault(StringUtils.trim(name), GenderTypeEnum.OTHER);
        }
        return genderMap.get(StringUtils.trim(name));
    }
}
