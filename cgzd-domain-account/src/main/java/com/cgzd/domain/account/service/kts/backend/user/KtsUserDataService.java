package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;

import java.util.Collection;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/14
 */
public interface KtsUserDataService {

    List<KtsUserDataBaseInfoVo> getUserDataBaseInfoListByIdCard(Collection<Integer> uuids);
}
