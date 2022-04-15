package com.cgzd.feign.account.feign;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.dto.sysuser.SysUserSearchParamDto;
import com.cgzd.common.account.vo.*;
import com.cgzd.common.pojo.account.entity.SysUserInfo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.AccountFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author zxz
 * @Version v1.0
 * @ClassName
 * @Date 2021/9/29 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@FeignClient(value = "cgzd-account", fallbackFactory = AccountFeignFallback.class, path = "/account", contextId = "account")
public interface AccountFeign {

    @PostMapping("/get/sysUser/v1")
    BaseResponse<SysUserInfoResultVo> getSysUserInfo(@RequestBody SysUserInfoDto sysUserInfoDto);

    @PostMapping("/get/appUser/v1")
    BaseResponse<AppUserInfoVo> getAppUserInfo(@RequestBody AppUserInfoDto dto);

    @PostMapping("/add/appUser/v1")
    BaseResponse<Integer> addAppUserInfo(@RequestBody AppUserInfoDto appUserInfo);

    /**
     * 更新或者保存用户信息
     */
    @PostMapping("/saveOrUpdate/v1")
    BaseResponse<AppUserInfoVo> saveOrUpdate(@RequestBody AppUserInfoDto dto);

    /**
     * 根据openId获取用户是否绑定手机号码
     *
     * @param openId
     * @return
     */
    @GetMapping("/findPhoneNumBindStatus/v1")
    BaseResponse<Boolean> findPhoneNumBindStatus(@RequestParam("openId") String openId);

    /**
     * 微信用户登录完成后绑定手机号码
     *
     * @param dto
     * @return
     */
    @PostMapping("/bindPhoneNum/v1")
    BaseResponse<AppUserInfoVo> bindPhoneNum(@RequestBody AppUserInfoDto dto);

    /**
     * 根据用户id集合获取用户信息
     *
     * @param userIds
     * @return
     */
    @GetMapping("/findAppUserInfoByUserIdList/v1")
    BaseResponse<List<AppUserInfoVo>> findAppUserInfoByUserIdList(@RequestParam("userIds") List<Long> userIds);

    /**
     * crm系统创建的用户信息同步
     *
     * @param dto
     * @return
     */
    @PostMapping("/registerAppUserInfoByCRM/v1")
    BaseResponse<AppUserInfoVo> registerAppUserInfoByCRM(@RequestBody AppUserInfoDto dto);

    /**
     * 代理商预制订单时创建APP用户信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/registerAppUserInfoByAgent/v1")
    BaseResponse<AppUserInfoVo> registerAppUserInfoByAgent(@RequestBody AppUserInfoDto dto);


    /**
     * @description 批量查询用户
     * @author wn
     * @param userIds
     * @updateTime 2021/11/8
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse
    */
    @PostMapping("/get/sysUsers/v1")
    BaseResponse<List<SysUserItemVo>> getSysUserByUserIds(@RequestBody List<Long> userIds);


    /**
	 * 批量查询用户名称
	 * @param userIds 用户id列表
	 * @return 用户名称列表
	 */
    @GetMapping("/get/getUsernames/v1")
    BaseResponse<List<SysUserDictVo>> getUsernames(@RequestParam("userIds") List<Long> userIds);

    /**
	 * 根据手机号查询用户信息
	 * @param phone 手机号
	 * @return 用户信息
	 */
    @GetMapping("/getByPhone/v1")
    BaseResponse<AppUserInfoVo> getAppUserByPhone(@RequestParam("phone") String phone);

     /**
	 * 根据手机号或姓名精确查询用户信息
	 * @param phoneOrName 手机号或姓名
	 * @return 用户信息
	 */
    @GetMapping("/getByPhoneOrName/v1")
    BaseResponse<List<AppUserInfoVo>> getAppUserByPhoneOrName(@RequestParam("phoneOrName") String phoneOrName);

    /**
     * 根据手机号查询用户信息
     * @param phone
     * @return
     */
    @GetMapping("/get/sysUser/byphone/v1")
    public BaseResponse<SysUserInfo> getSysUserByPhone(@RequestParam("phone")String phone);

    /**
     * APP用户根据userId查询信息
     *
     * @param userId 用户id
     * @return 用户信息
     */
    @GetMapping("/get/byUserId/v1/{userId}")
    BaseResponse<AppUserInfoVo> byUserId(@PathVariable("userId") Long userId);


    /**
     * 根据条件查询sysUser
     * @param searchParamDto
     * @return
     */
    @PostMapping("/search/sysUser/v1")
    BaseResponse<PageResult<SysUserDictVo>> searchSysUser(@RequestBody @Valid SysUserSearchParamDto searchParamDto);
    /**
     * 教育云身份证登录 根据用户名获取 教育云pc用户登录信息
     * @param dto
     * @return
     */
    @PostMapping("/get/EduxlysysUser/v1")
    BaseResponse<KtsUsersVO> getEduxlySysUserInfo(@RequestBody SysUserInfoDto dto);

    /**
     * 教育云身份证登录
     * @param dto
     * @return
     */
    @PostMapping("/get/getEduxlyIdcardUserInfo/v1")
    BaseResponse<KtsUsersVO> getEduxlyIdcardUserInfo(@RequestBody SysUserInfoDto dto);


    /**
     * 教育云 手机号验证码登录
     * @param phone
     * @return
     */
    @GetMapping("/get/getEduxlyPhoneInfo/v1")
    BaseResponse<KtsUsersVO> getEduxlyPhoneInfo(@RequestParam(value = "phone") String phone, @RequestParam(value = "source") String source);
    /**
     * @description: 获取登录信息
     * @author cgzd
     * @date 2022/3/7 15:10
     * @version 1.0
     */
    @PostMapping("/getKtsUserInfo/v1")
    BaseResponse<AppUserInfoVo> getKtsUserInfo(@RequestBody AppUserInfoDto dto);
    /**
     * @description: 根据openid查询用户
     * @author cgzd
     * @date 2022/3/8 15:37
     * @version 1.0
     */
    @PostMapping("/getUserByOpenId/v1")
    BaseResponse<AppUserInfoVo> getUserByOpenId(@RequestBody AppUserInfoDto dto);


    /**
     * 微信扫码手机号码
     */
    @PostMapping("/bindWechaTPhoneNum/v1")
    BaseResponse<AppUserInfoVo> bindWechaTPhoneNum(@RequestBody AppUserInfoDto dto);

     /* @Description 根据用户Id查询数据库中是否存在改用户
     * @param: userId
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<java.util.Map>
     * @Author: hongyu.guo
     * @Date: 2022/2/23 10:12
     */
    @GetMapping("/get/getCount/{userId}")
    BaseResponse<Map<String,Integer>> getCountByUserId(@PathVariable("userId") Long userId);

    /**
     * 用户和币余额消费
     * @param userBalanceDTO
     * @return
     */
    @PostMapping("/balance/consume/v1/")
    public BaseResponse<Boolean> balanceConsume(@Validated SysAccountUserBalanceDTO userBalanceDTO);

     /**
     * 批量查询用户名称
     * @param userIds
     * @return
     */
    @PostMapping("/get/getUsernamesList/v1")
    BaseResponse<List<SysUserDictVo>> getUsernamesList(@RequestBody Set<Long> userIds);
}
