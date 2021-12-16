package com.cgzd.domain.account.dao;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.domain.account.entity.AppUserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AppUserInfoDao {

	AppUserInfo getUserInfo(AppUserInfoDto appUserInfoDTO);

	/**
	 * 根据username获取C端用户对象
	 *
	 * @param username
	 * @return
	 */
	AppUserInfo findByUsername(@Param("username") String username);

	/**
	 * 检查是否绑定过微信登录
	 *
	 * @param phoneNumber
	 * @return
	 */
	AppUserInfo findByPhoneNumberAndWechat(@Param("phoneNumber") String phoneNumber);

	/**
	 * 根据openId获取C端用户对象
	 *
	 * @param openId
	 * @return
	 */
	AppUserInfo findByOpenId(@Param("openId") String openId);

	int insertUserInfo(AppUserInfo appUserInfo);

	/**
	 * 修改C端用户信息
	 *
	 * @param appUserInfo
	 * @return
	 */
    int update(AppUserInfo appUserInfo);

	/**
	 * 修改C端用户信息
	 *
	 * @param appUserInfo
	 * @return
	 */
    int updateAppUserInfo(AppUserInfo appUserInfo);

	/**
	 * 根据用户名绑定手机号
	 *
	 * @param appUserInfo
	 * @return
	 */
	int updateAppUserPhoneNum(AppUserInfo appUserInfo);

	/**
	 * 根据openId绑定手机号
	 *
	 * @param appUserInfo
	 * @return
	 */
	int updateAppUserPhoneNumByOpenId(AppUserInfo appUserInfo);

	/**
	 * 根据用户id集合获取用户信息
	 *
	 * @param userIds
	 * @return
	 */
	List<AppUserInfo> findAppUserInfoByUserIdList(@Param("userIds") List<Long> userIds);

	/**
	 * 根据手机号查询用户信息
	 * @param phone 手机号
	 * @return 用户信息
	 */
	AppUserInfo findByPhone(@Param("phone") String phone);

}
