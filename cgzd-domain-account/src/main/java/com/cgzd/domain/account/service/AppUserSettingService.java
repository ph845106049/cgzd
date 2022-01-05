package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppUserSettingDto;
import com.cgzd.common.account.vo.AppUserSettingVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.domain.account.service.AppUserSettingService
 * @Date 2022/1/4 20:41
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
public interface AppUserSettingService {

    /**
     * 根据用户id查询用户设置信息
     * @param userId
     * @return
     */
    public BaseResponse<AppUserSettingVo> getSettingInfo(Long userId);


    /**
     * 保存设置
     * @param appUserSettingDto
     * @return
     */
    public BaseResponse saveSettingInfo(AppUserSettingDto appUserSettingDto);
}
