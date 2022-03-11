package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;

public interface LoginService {

    /**
     * @description: 获取登录信息
     * @author cgzd
     * @date 2022/3/7 15:10
     * @version 1.0
     */
    BaseResponse<AppUserInfoVo> getKtsUserInfo(AppUserInfoDto dto);
}
