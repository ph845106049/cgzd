package com.cgzd.domain.account.service;

import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.AppUserInfo;
import com.cgzd.domain.account.entity.SysAccountBalance;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date
 * @Description <用户消费明细服务类>
 * @Copyright <成功之道>
 */
public interface ISysAccountBalanceService {

    /**
     * 保存消费流水
     *
     * @return
     */
    int saveSysAccountBalance(SysAccountBalance entity);

    /**
     * 更新用户余额和保存用户流水
     *
     * @param userInfo
     * @param balance
     */
    boolean updateUserBalanceAndSaveAccountBalance(AppUserInfo userInfo, SysAccountBalance balance);
}
