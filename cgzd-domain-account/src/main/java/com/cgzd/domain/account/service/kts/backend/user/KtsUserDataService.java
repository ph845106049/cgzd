package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsUserData;

import java.util.Collection;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/14
 */
public interface KtsUserDataService {

    List<KtsUserDataBaseInfoVo> getUserDataBaseInfoListByIdCard(Collection<Integer> uuids);

    KtsUserData getUserDataByUuid(Integer userDataId);
    KtsUserDataBaseInfoVo getUserDataByUserId(Integer userId,String source);

    BaseResponse<Boolean> editStatus(Integer uuid, boolean status);
}
