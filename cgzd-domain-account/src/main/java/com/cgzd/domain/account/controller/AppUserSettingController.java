package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.AppUserSettingDto;
import com.cgzd.common.account.vo.AppUserSettingVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AppUserSettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author jinhui.yu
 * @Version v1.0
 * @ClassName com.cgzd.account.controller.AppUserSettingController
 * @Date 2022/01/04 20:10
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@RestController
@RequestMapping("/account/user/setting")
public class AppUserSettingController {

    @Autowired
    private AppUserSettingService appUserSettingService;

    /**
     * 根据用户id查询用户设置信息
     * @param userId
     * @return
     */
    @GetMapping("/get/settingInfo/v1")
    public BaseResponse<AppUserSettingVo>  getSettingInfo(@RequestHeader("userId")Long userId){
        return appUserSettingService.getSettingInfo(userId);
    }


    /**
     * 保存设置
     * @param appUserSettingDto
     * @return
     */
    @PostMapping("/save/settingInfo/v1")
    public BaseResponse saveSettingInfo(@RequestBody @Validated AppUserSettingDto appUserSettingDto){
        return appUserSettingService.saveSettingInfo(appUserSettingDto);
    }


}
