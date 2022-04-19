package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppUserBaseInfoDto;
import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.dto.sysuser.SysUserSearchParamDto;
import com.cgzd.common.account.vo.*;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.SysUserInfo;

import java.util.List;
import java.util.Map;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.account.service.AccountService
 * @Date 2021/9/17 10:31
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
public interface AccountService {

    /**
     * 查询用户信息
     *
     * @param sysUserInfoDTO
     * @return
     */
    SysUserInfoResultVo getSysUserInfo(SysUserInfoDto sysUserInfoDTO);

    /**
     * 查询用户信息
     *
     * @param appUserInfoDTO
     * @return
     */
    AppUserInfoVo getAppUserInfo(AppUserInfoDto appUserInfoDTO);

    /**
     * 添加sys用户信息
     *
     * @param sysUserInfo
     * @return
     */
    BaseResponse addUserInfo(SysUserInfo sysUserInfo);

    /**
     * 更新中台系统 登录账号
     *
     * @param mobile    新手机号
     * @param oldMobile 旧手机号
     * @return
     */
    BaseResponse updateSysUserMobile(String mobile, String oldMobile);

    /**
     * 添加app用户信息
     *
     * @param appUserInfo
     * @return
     */
    int addAppUserInfo(AppUserInfoDto appUserInfo);

    /**
     * 更新或者保存用户信息
     *
     * @param dto
     * @return
     */
    BaseResponse<AppUserInfoVo> saveOrUpdate(AppUserInfoDto dto);


    /**
     * 更新用户基本信息
     *
     * @param appUserBaseInfoDto
     * @return
     */
    public BaseResponse updateUserInfo(AppUserBaseInfoDto appUserBaseInfoDto);

    /**
     * 根据openId获取是否绑定手机号
     *
     * @param openId
     * @return
     */
    BaseResponse<Boolean> findPhoneNumBindStatus(String openId);

    /**
     * 用户绑定手机号码
     *
     * @param dto
     * @return
     */
    BaseResponse<AppUserInfoVo> bindPhoneNum(AppUserInfoDto dto);

    /**
     * 根据用户id集合获取用户信息
     *
     * @param userIds
     * @return
     */
    BaseResponse<List<AppUserInfoVo>> findAppUserInfoByUserIdList(List<Long> userIds);

    /**
     * crm系统创建的用户信息同步
     *
     * @param dto
     * @return
     */
    BaseResponse<AppUserInfoVo> registerAppUserInfoByCRM(AppUserInfoDto dto);

    /**
     * @param userIds
     * @description 批量查询用户
     * @author wn
     * @updateTime 2021/11/8
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.domain.account.entity.SysUserInfo>
     */
    BaseResponse<List<SysUserItemVo>> getSysUserByIds(List<Long> userIds);

    /**
     * 根据id查询用户信息
     *
     * @param userId 用户id
     * @return 用户信息
     */
    BaseResponse<AppUserBaseVo> getAppUserInfoByUserId(Long userId);

    /**
     * 获取所有用户字典
     *
     * @return 所有用户
     */
    BaseResponse<List<SysUserDictVo>> getSysUserDicts(String name);

    /**
     * 批量查询用户名称
     *
     * @param userIds 用户id列表
     * @return 用户名称列表
     */
    BaseResponse<List<SysUserDictVo>> getUsernames(List<Long> userIds);

    /**
     * 根据手机号查询用户信息
     *
     * @param phone 手机号
     * @return 用户信息
     */
    BaseResponse<AppUserInfoVo> getAppUserByPhone(String phone);

    /**
     * 查询app用户字典
     *
     * @param name 用户id列表
     * @return app用户列表
     */
    BaseResponse<List<AppUserDictVo>> getAppUsers(String name);

    /**
     * 根据手机号或姓名精确查询用户信息
     *
     * @param phoneOrName 手机号或姓名
     * @return 用户信息
     */
    BaseResponse<List<AppUserInfoVo>> getAppUserByPhoneOrName(String phoneOrName);

    /**
     * 获取所有中台用户和代理商用户字典（下拉展示）
     *
     * @return 所有用户
     */
    BaseResponse<List<SysUserDictVo>> getSysAndAgentUserDicts(String name);

    /**
     * 根据手机号查询用户信息
     *
     * @param phone
     * @return
     */
    BaseResponse<SysUserInfo> getSysUserByPhone(String phone);

    /**
     * APP用户注销
     *
     * @param userId 用户ID
     * @return 返回操作结果
     */
    BaseResponse logout(String userId);

    /**
     * APP用户根据userId查询信息
     *
     * @param userId 用户id
     * @return 返回用户信息
     */
    BaseResponse<AppUserInfoVo> byUserId(Long userId);


    /**
     * 代理商预制订单时创建APP用户信息
     *
     * @param dto
     * @return
     */
    BaseResponse<AppUserInfoVo> registerAppUserInfoByAgent(AppUserInfoDto dto);

    /**
     * 根据条件查询sysUser
     *
     * @param searchParamDto
     * @return
     */
    BaseResponse<PageResult<SysUserDictVo>> searchSysUser(SysUserSearchParamDto searchParamDto);

    BaseResponse<AppUserInfoVo> getUserByOpenId(AppUserInfoDto appUserInfoDto);

    BaseResponse<AppUserInfoVo> bindWechaTPhoneNum(AppUserInfoDto dto);

    /**
     * @Description 根据用户Id查询数据库中是否存在该用户
     * @param: userId
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<java.util.Map>
     * @Author: hongyu.guo
     * @Date: 2022/2/23 10:05
     */
    BaseResponse<Map<String, Integer>> getCountByUserId(Long userId);

    /**
     * 获取用户账户余额
     * @param userId
     * @return
     */
    BaseResponse<AppUserBalanceVo> balanceByUserId(Long userId);

    /**
     * 用户账户余额消费
     * @param userBalanceDTO
     * @return
     */
    BaseResponse<Boolean> balanceConsume(SysAccountUserBalanceDTO userBalanceDTO);
	/**
	 * 根据条件查询sysUser
	 * @return
	 */
	KtsUsersVO getEduxlySysUserInfo(SysUserInfoDto dto);


	/**
	 * 根据身份证获取 教育云用户的信息
	 * @param dto
	 * @return
	 */
	KtsUsersVO getEduxlyIdcardUserInfo(SysUserInfoDto dto);


	/**
	 * 教育云 根据手机获取用户信息
	 * @param phone
	 * @return
	 */
	KtsUsersVO getEduxlyPhoneInfo(String phone,String source);




}
