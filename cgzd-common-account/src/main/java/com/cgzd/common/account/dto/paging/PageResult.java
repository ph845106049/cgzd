package com.cgzd.common.account.dto.paging;

import lombok.Data;

import java.util.List;

/**
 * @author wangnan
 * @create 2021/12/3
 */
@Data
public class PageResult<T> {

    private List<T> pageDataList;
    private Long total;
}
