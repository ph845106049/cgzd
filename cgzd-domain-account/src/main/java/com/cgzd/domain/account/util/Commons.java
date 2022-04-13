package com.cgzd.domain.account.util;

import com.github.pagehelper.Page;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.function.BiFunction;
import java.util.function.Function;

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
    /**
     * 获得最大行数
     *
     * @param total 总数量
     * @param rows  每页行数
     * @return 返回最大行数
     */
    public static int getMaxPge(final int total, final int rows) {
        float totalF = total;
        if (total < 1 || rows < 1) {
            return 0;
        }
        int pages = (int) Math.ceil(totalF / rows);
        return pages;
    }

    public static <T> void pageForeach(BiFunction<Integer, Integer, Page<T>> function,
                                       Function<Page<T>, Boolean> handler, Integer pageStart, Integer pageSize) {
        int pages = 1;
        if (function == null || handler == null) {
            return;
        }
        for (int pageNum = pageStart; pageNum <= pages; pageNum++) {
            final Page<T> pageResponse = function.apply(pageNum, pageSize);
            final int totalCount = (int)pageResponse.getTotal();
            if (pages == 1) {
                pages = Commons.getMaxPge(totalCount, pageSize);
            }
            if (pageResponse != null) {
                pageResponse.setPageSize(pageSize);
                pageResponse.setTotal(pages);             }
            if (!handler.apply(pageResponse)) {
                return;
            }
        }


    }


    /**
     * 获得数量
     *
     * @param collection
     * @return 返回0表示 参数为null或者集合为空
     */
    public static int getCollectionSize(Collection collection) {
        if (collection == null) {
            return 0;
        }
        return collection.size();
    }
}
