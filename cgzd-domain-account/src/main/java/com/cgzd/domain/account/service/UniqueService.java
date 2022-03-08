package com.cgzd.domain.account.service;

import java.util.List;

public interface UniqueService {

    /**
     * 获取单个雪花主键
     */
    Long getSnowKey();

    /**
     * 批量获取雪花主键
     * @param length 需要获取的主键数量
     */
    List<Long> getSnowKeys(Integer length);
}
