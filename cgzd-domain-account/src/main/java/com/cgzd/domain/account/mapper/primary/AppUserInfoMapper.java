package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.vo.AppUserDictVo;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.domain.account.entity.AppUserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AppUserInfoMapper {

	AppUserInfo getUserInfo(AppUserInfoDto appUserInfoDTO);

	/**
	 * 根据username获取C端用户对象
	 *
	 * @param username
	 * @return
	 */
	AppUserInfo findByUsername(@Param("username") String username);

	/**
	 * 根据name模糊查询app用户（姓名或者昵称）
	 *
	 * @param name
	 * @return
	 */
	List<AppUserDictVo> findByFullName(@Param("name") String name);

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
     * 更新用户余额
     *
     * @param appUserInfo
     * @return
     */
    int updateUserBalance(AppUserInfo appUserInfo);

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

	 /**
	 * 根据手机号或姓名精确查询用户信息
	 * @param phoneOrName 手机号或姓名
	 * @return 用户信息
	 */
	List<AppUserInfo> findByPhoneOrName(@Param("phoneOrName") String phoneOrName);

	/**
	 * 操作用户信息，完成已停用与已删除状态的修改
	 *
	 * @param userId
	 * @return
	 */
	Integer updateLogout(@Param("userId") Long userId);

	/**
	 * 根据userId获取C端用户对象
	 *
	 * @param userId
	 * @return
	 */
	AppUserInfo findById(@Param("userId") Long userId);



    AppUserInfoVo getUserByOpenId(AppUserInfoDto dto);

	/**
	 * 查询是否存在使用该手机的用户  手机或微信字段
	 */
	AppUserInfo findUserByPhone(@Param("phone") String phone);


	/**
	 * 根据unionId获取C端用户对象
	 *
	 * @param unionId
	 * @return
	 */
	AppUserInfo findByUnionId(@Param("unionId") String unionId);

	int updateAppUserInfoByUserId(AppUserInfo appUserInfo);
}
