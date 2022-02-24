package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.AppUserSettingDto;
import com.cgzd.common.account.vo.AppUserSettingVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AppUserSettingMapper {

	/**
	 * 根据用户id查询用户设置信息
	 * @param userId
	 * @return
	 */
	public AppUserSettingVo getSettingInfo(@Param("userId")Long userId);

	/**
	 * 保存设置
	 * @param appUserSettingDto
	 * @return
	 */
	public int saveSettingInfo(AppUserSettingDto appUserSettingDto);


	/**
	 * 更新设置
	 * @param appUserSettingDto
	 * @return
	 */
	public int updateSettingInfo(AppUserSettingDto appUserSettingDto);

}
