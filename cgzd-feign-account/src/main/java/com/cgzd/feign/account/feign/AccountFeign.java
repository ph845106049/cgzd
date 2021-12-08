package com.cgzd.feign.account.feign;

import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserItemVo;
import com.cgzd.common.pojo.account.dto.AppUserInfoDTO;
import com.cgzd.common.pojo.account.dto.SysUserInfoDTO;
import com.cgzd.common.pojo.account.entity.AppUserInfo;
import com.cgzd.common.pojo.account.entity.SysUserInfo;
import com.cgzd.common.pojo.account.vo.AppUserInfoVO;
import com.cgzd.common.pojo.account.vo.SysUserInfoVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.pojo.user.dto.UserInfoDTO;
import com.cgzd.feign.account.fallback.AccountFeignFallback;
import com.github.pagehelper.PageInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zxz
 * @Version v1.0
 * @ClassName
 * @Date 2021/9/29 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@FeignClient(value = "cgzd-account", fallbackFactory = AccountFeignFallback.class, path = "/account")
public interface AccountFeign {

    @PostMapping("/get/sysUser/v1")
    BaseResponse<SysUserInfoVO> getSysUserInfo(@RequestBody SysUserInfoDTO sysUserInfoDTO);

    @PostMapping("/get/appUser/v1")
    BaseResponse<AppUserInfoVO> getAppUserInfo(@RequestBody AppUserInfoDTO appUserInfoDTO);

    @PostMapping("/add/appUser/v1")
    BaseResponse addAppUserInfo(@RequestBody AppUserInfo appUserInfo);

    /**
     * 更新或者保存用户信息
     *
     * @param appUserInfoDTO
     * @return
     */
    @PostMapping("/saveOrUpdate/v1")
    BaseResponse saveOrUpdate(@RequestBody AppUserInfoDTO appUserInfoDTO);

    @PostMapping("/update/user/v1")
    int updateUserInfo(@RequestBody @Validated UserInfoDTO userInfoDTO);

    @GetMapping("/get/user/list/v1")
    BaseResponse<PageInfo> getUserList(@RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
                                       @RequestParam(value = "pageSize", defaultValue = "10") int pageSize);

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
    BaseResponse<AppUserInfo> bindPhoneNum(@RequestBody AppUserInfoDTO dto);

    /**
     * 根据用户id集合获取用户信息
     *
     * @param userIds
     * @return
     */
    @GetMapping("/findAppUserInfoByUserIdList/v1")
    BaseResponse<List<AppUserInfoVO>> findAppUserInfoByUserIdList(@RequestParam("userIds") List<Long> userIds);

    /**
     * crm系统创建的用户信息同步
     *
     * @param dto
     * @return
     */
    @PostMapping("/registerAppUserInfoByCRM/v1")
    BaseResponse<AppUserInfoVO> registerAppUserInfoByCRM(@RequestBody AppUserInfoDTO dto);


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
}
