package com.cgzd.domain.account.util.kts;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/3/11
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class KtsUserDataUtil {

    /**
     * 将userData的RegionTreePath 转成List
     * @param regionTreePath
     * @param setter
     * @return
     */
    public static List<Integer> convertRegionTreePathToList(String regionTreePath, Consumer<List<Integer>> setter) {
        if (StringUtils.isNotBlank(regionTreePath)) {
            List<Integer> regionCodes = Arrays.stream(regionTreePath.split(",")).filter(StringUtils::isNotBlank).map(NumberUtils::toInt).collect(Collectors.toList());
            if (setter != null) {
                setter.accept(regionCodes);
            }
            return regionCodes;
        }
        return new ArrayList<>();
    }
    /**
     * 将userData的RegionTreePath 转成List
     * @param regionTreePath
     * @return
     */
    public static List<Integer> convertRegionTreePathToList(String regionTreePath){
        return convertRegionTreePathToList(regionTreePath,null);
    }
    public static String convertRegionListToTrePath(List<Integer> regionList){
        StringJoiner stringJoiner = new StringJoiner(",", ",", "");
        if (CollectionUtils.isNotEmpty(regionList)) {
            regionList.stream().map(String::valueOf).forEach(stringJoiner::add);
        }
        return stringJoiner.toString();
    }
}
