package com.cgzd.domain.account.util.kts;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/3/20
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RankPathUtil {
    /**
     *
     * @param rankPath
     * @param setter
     * @return
     */
    public static List<Integer> convertRankPathToList(String rankPath, Consumer<List<Integer>> setter) {
        if (StringUtils.isNotBlank(rankPath)) {
            List<Integer> regionCodes = Arrays.stream(rankPath.split(",")).filter(StringUtils::isNotBlank).map(NumberUtils::toInt).collect(Collectors.toList());
            if (setter != null) {
                setter.accept(regionCodes);
            }
            return regionCodes;
        }
        return new ArrayList<>();
    }
    /**
     *
     * @param regionTreePath
     * @return
     */
    public static List<Integer> convertRankPathToList(String regionTreePath){
        return convertRankPathToList(regionTreePath,null);
    }
}
