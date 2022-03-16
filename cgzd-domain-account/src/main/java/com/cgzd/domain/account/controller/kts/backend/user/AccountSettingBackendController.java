package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.http.Header;
import com.cgzd.common.account.dto.kts.backend.user.account.SettingAccountInfoParam;
import com.cgzd.common.account.dto.kts.backend.user.account.UpdatePasswordParam;
import com.cgzd.common.account.vo.kts.user.KtsAccountSettingVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.base.BaseController;
import com.cgzd.domain.account.service.kts.backend.user.AccountSettingBackendService;
import com.netflix.ribbon.proxy.annotation.Http;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangnan
 * @create 2022/3/16
 */
@RestController
@Slf4j
@Validated
@RequestMapping( "/account/kts/backend/user/setting")
public class AccountSettingBackendController  extends BaseController {

    @Resource
    private AccountSettingBackendService accountSettingBackendService;
    @GetMapping("/getAccountInfo")
   public BaseResponse<KtsAccountSettingVo> getAccountInfo(){
        Integer uuid= getHeaderForUserDataUUId();
        BaseResponse<KtsAccountSettingVo> accountInfo = accountSettingBackendService.getAccountInfo(uuid);
        return accountInfo;
    }

    @PutMapping("/settingAccountInfo")
    public BaseResponse<Boolean> settingAccountInfo( @RequestBody @Valid SettingAccountInfoParam settingParam){
        Integer uuid= getHeaderForUserDataUUId();
        BaseResponse<Boolean> baseResponse = accountSettingBackendService.settingAccountInfo(uuid, settingParam);
        return baseResponse;
    }
    @PutMapping("/updatePwd")
    public BaseResponse<Boolean> updatePwd(  @RequestBody @Valid UpdatePasswordParam settingParam){
        Integer uuid= getHeaderForUserDataUUId();
        BaseResponse<Boolean> baseResponse = accountSettingBackendService.updatePwd(uuid, settingParam);
        return baseResponse;
    }

}
