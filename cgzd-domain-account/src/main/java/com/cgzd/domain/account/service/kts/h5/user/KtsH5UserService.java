package com.cgzd.domain.account.service.kts.h5.user;

import com.cgzd.common.account.dto.kts.h5.UserDataEditReq;
import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyContact;

/**
 * @author dlkang
 * @create 2022/3/3 14:41
 * @description
 */
public interface KtsH5UserService {

    /**
     * 通过userId、userSource获取用户详情
     *
     * @param uuid       userDataUUID
     * @param userSource 用户类型
     * @return
     */
    UserDetailCard userDetail(String uuid, String userSource);

    /**
     * 通过uuid获取用户详情
     *
     * @param uuid uuid
     * @return
     */
    UserDetailCard userDetail(String uuid);


    /**
     * 用户更新
     *
     * @param userDataEditReq
     */
    void userEdit(UserDataEditReq userDataEditReq);


    /**
     * 获取紧急联系人
     * @param uuid
     * @return
     */
    UserEmergencyContact queryEmergencyContact(String uuid);
}
