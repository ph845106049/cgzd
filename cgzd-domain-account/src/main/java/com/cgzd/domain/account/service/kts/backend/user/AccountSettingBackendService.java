package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.account.SettingAccountInfoParam;
import com.cgzd.common.account.dto.kts.backend.user.account.UpdatePasswordParam;
import com.cgzd.common.account.vo.kts.user.KtsAccountSettingVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;

import javax.validation.Valid;

/**
 * @author wangnan
 * @create 2022/3/16
 */
public interface AccountSettingBackendService {

    BaseResponse<Boolean> settingAccountInfo(Integer uuid, SettingAccountInfoParam settingParam);

    BaseResponse<Boolean> updatePwd(Integer uuid, @Valid UpdatePasswordParam settingParam);

    BaseResponse<KtsAccountSettingVo> getAccountInfo(Integer uuid);
}
