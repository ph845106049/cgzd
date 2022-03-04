package com.cgzd.domain.account.service.kts.h5.user;

import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserDetailResp;

/**
 * @author dlkang
 * @create 2022/3/3 14:41
 * @description
 */
public interface KtsH5UserService {

    /**
     * 通过userId、userSource获取用户详情
     *
     * @param userId     用户id
     * @param userSource 用户类型
     * @return
     */
    UserDetailCard userDetail(Long userId, String userSource);
}
