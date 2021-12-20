package com.cgzd.domain.account.controller;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.vo.*;
import com.cgzd.domain.account.service.AccountService;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zxz
 * @Version v1.0
 * @ClassName com.cgzd.account.controller.AccountController
 * @Date 2021/9/16 20:10
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@RestController
@RequestMapping("/account")
@RefreshScope
public class AccountController {

    @Autowired
    private AccountService accountService;


    @PostMapping("/get/sysUser/v1")
    public SysUserInfoResultVo getSysUserInfo(@RequestBody SysUserInfoDto dto){
        return accountService.getSysUserInfo(dto);
    }

    @PostMapping("/get/appUser/v1")
    public BaseResponse<AppUserInfoVo> getAppUserInfo(@RequestBody AppUserInfoDto dto){
    	return BaseResponse.success(accountService.getAppUserInfo(dto));
    }

    @PostMapping("/add/appUser/v1")
    public BaseResponse<Integer> addAppUserInfo(@RequestBody AppUserInfoDto appUserInfo){
        return BaseResponse.success(accountService.addAppUserInfo(appUserInfo));
    }

    /**
     * 更新或者保存用户信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/saveOrUpdate/v1")
    public BaseResponse<AppUserInfoVo> saveOrUpdate(@RequestBody AppUserInfoDto dto){
        log.info("account服务更新或者保存用户信息 -> {}", JSONObject.toJSONString(dto));
        return accountService.saveOrUpdate(dto);
    }

    /**
     * 根据openId获取是否绑定手机号
     *
     * @param openId
     * @return
     */
    @GetMapping("/findPhoneNumBindStatus/v1")
    public BaseResponse<Boolean> findPhoneNumBindStatus(@RequestParam("openId") String openId){
        log.info("account服务根据openId获取是否绑定手机号 openId -> {}", openId);
        return accountService.findPhoneNumBindStatus(openId) ;
    }

    /**
     * 用户绑定手机号码
     *
     * @param dto
     * @return
     */
    @PostMapping("/bindPhoneNum/v1")
    public BaseResponse<AppUserInfoVo> bindPhoneNum(@RequestBody AppUserInfoDto dto){
        log.info("account服务用户绑定手机号码 phoneNumber -> {}", dto);
        return accountService.bindPhoneNum(dto) ;
    }

    /**
     * 根据用户id集合获取用户信息
     *
     * @param userIds
     * @return
     */
    @GetMapping("/findAppUserInfoByUserIdList/v1")
    public BaseResponse<List<AppUserInfoVo>> findAppUserInfoByUserIdList(@RequestParam("userIds") List<Long> userIds) {
        log.info("account服务根据用户id集合获取用户信息 userIds -> {}", userIds);
        return accountService.findAppUserInfoByUserIdList(userIds) ;
    }

    /**
	 * 根据id查询用户信息
	 * @param userId 用户id
	 * @return 用户信息
	 */
    @GetMapping("/get/appUserInfo/v1")
    BaseResponse<AppUserBaseVo> getAppUserInfoByUserId(@RequestHeader(value = "userId") Long userId){
        return accountService.getAppUserInfoByUserId(userId);
    }

    /**
     * crm系统创建的用户信息同步
     *
     * @param dto
     * @return
     */
    @PostMapping("/registerAppUserInfoByCRM/v1")
    public BaseResponse<AppUserInfoVo> registerAppUserInfoByCRM(@RequestBody AppUserInfoDto dto) {
        log.info("account服务crm系统创建的用户信息同步 dto -> {}", dto);
        return accountService.registerAppUserInfoByCRM(dto) ;
    }

    @PostMapping("/get/sysUsers/v1")
    BaseResponse<List<SysUserItemVo>> getSysUserByUserIds(@RequestBody List<Long> userIds){
        return accountService.getSysUserByIds(userIds);
    }

    /**
     * 获取所有中台用户字典（下拉展示）
     * @return 所有用户
     */
    @GetMapping("/get/sysUserDict/v1")
    BaseResponse<List<SysUserDictVo>> getSysUserDicts(){
        return accountService.getSysUserDicts();
    }

     /**
	 * 批量查询用户名称
	 * @param userIds 用户id列表
	 * @return 用户名称列表
	 */
    @GetMapping("/get/getUsernames/v1")
    BaseResponse<List<SysUserDictVo>> getUsernames(@RequestParam("userIds") List<Long> userIds) {
        return accountService.getUsernames(userIds);
    }

    /**
	 * 根据手机号查询用户信息
	 * @param phone 手机号
	 * @return 用户信息
	 */
    @GetMapping("/getByPhone/v1")
    BaseResponse<AppUserInfoVo> getAppUserByPhone(@RequestParam("phone") String phone) {
        return accountService.getAppUserByPhone(phone);
    }

    /**
	 * 根据手机号或姓名精确查询用户信息
	 * @param phoneOrName 手机号或姓名
	 * @return 用户信息
	 */
    @GetMapping("/getByPhoneOrName/v1")
    BaseResponse<List<AppUserInfoVo>> getAppUserByPhoneOrName(@RequestParam("phoneOrName") String phoneOrName) {
        return accountService.getAppUserByPhoneOrName(phoneOrName);
    }

    /**
	 * 查询app用户字典
	 * @param name 用户id列表
	 * @return app用户列表
	 */
    @GetMapping("/get/getAppUsers/v1")
    BaseResponse<List<AppUserDictVo>> getAppUsers(@RequestParam(value = "name", required = false) String name) {
        return accountService.getAppUsers(name);
    }

}
