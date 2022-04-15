package com.cgzd.common.account.dto.paging;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangnan
 * @create 2022/2/10
 */
@Data
public class PageBaseParam {
    private Integer pageNum=1;
    private Integer pageSize=15;
}
