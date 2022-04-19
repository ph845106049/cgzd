package com.cgzd.domain.account.mapper.primary;

import com.cgzd.domain.account.entity.SysAccountBalance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysAccountBalanceMapper {
    /**
     * 保存消费流水
     * @param entity
     * @return
     */
    int saveSysAccountBalance(SysAccountBalance entity);
}