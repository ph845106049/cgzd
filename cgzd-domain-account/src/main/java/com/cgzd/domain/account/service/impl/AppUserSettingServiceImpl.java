package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.dto.AppUserSettingDto;
import com.cgzd.common.account.vo.AppUserSettingVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.mapper.AppUserSettingMapper;
import com.cgzd.domain.account.service.AppUserSettingService;
import com.cgzd.domain.account.service.UniqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.domain.account.service.impl.AppUserSettingServiceImpl
 * @Date 2022/1/4 20:41
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Service
public class AppUserSettingServiceImpl implements AppUserSettingService {

    @Autowired
    private AppUserSettingMapper appUserSettingMapper;
    @Resource
    private UniqueService uniqueService;

    /**
     * 根据用户id查询用户设置信息
     * @param userId
     * @return
     */
    public BaseResponse<AppUserSettingVo> getSettingInfo(Long userId){
        AppUserSettingVo appUserSettingVo = new AppUserSettingVo();
        AppUserSettingVo settingInfo = appUserSettingMapper.getSettingInfo(userId);
        if(null != settingInfo){
            appUserSettingVo = settingInfo;
        }
        return BaseResponse.success(appUserSettingVo);
    }

    /**
     * 保存设置
     * @param appUserSettingDto
     * @return
     */
    public BaseResponse saveSettingInfo(AppUserSettingDto appUserSettingDto){
        AppUserSettingVo settingInfo = appUserSettingMapper.getSettingInfo(appUserSettingDto.getUserId());
        if(null == settingInfo){
            appUserSettingDto.setId(uniqueService.getSnowKey());
            appUserSettingDto.setCreateTime(new Date());
            int result = appUserSettingMapper.saveSettingInfo(appUserSettingDto);
            return BaseResponse.success(result);
        }
        appUserSettingDto.setUpdateTime(new Date());
        int updateResult = appUserSettingMapper.updateSettingInfo(appUserSettingDto);
        return BaseResponse.success(updateResult);
    }

}
