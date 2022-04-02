/**
 * FileName: SysAccountBalanceServiceImpl
 * Author:   lichangtong
 * Date:     2022/3/31 15:05
 * Description:
 * History:
 */

package com.cgzd.domain.account.service.impl;

import com.cgzd.domain.account.entity.AppUserInfo;
import com.cgzd.domain.account.entity.SysAccountBalance;
import com.cgzd.domain.account.mapper.primary.AppUserInfoMapper;
import com.cgzd.domain.account.mapper.primary.SysAccountBalanceMapper;
import com.cgzd.domain.account.service.ISysAccountBalanceService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 15:05
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Service
@Slf4j
public class SysAccountBalanceServiceImpl implements ISysAccountBalanceService {
    private final static int LINE = 1;
    @Autowired
    private SysAccountBalanceMapper balanceMapper;

    @Autowired
    private AppUserInfoMapper appUserInfoMapper;


    @Override
    public int saveSysAccountBalance(SysAccountBalance entity) {
        return balanceMapper.saveSysAccountBalance(entity);
    }

    @SneakyThrows
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserBalanceAndSaveAccountBalance(AppUserInfo userInfo, SysAccountBalance balance) {
        log.info("充值修改余额和保存流水处理:{},{}", userInfo, balance);
        if (appUserInfoMapper.update(userInfo) == LINE && balanceMapper.saveSysAccountBalance(balance) == LINE) {
            return true;
        }
        log.error("充值修改余额和保存流水处理失败，数据回滚;user{},流水{}", userInfo, balance);
        throw new Exception("充值修改余额和保存流水处理失败，数据回滚");
    }
}
