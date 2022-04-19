package com.cgzd.domain.account.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.AppUserBaseInfoDto;
import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import com.cgzd.common.account.vo.AppUserBalanceVo;
import com.cgzd.common.account.vo.AppUserBaseVo;
import com.cgzd.common.account.vo.AppUserDictVo;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.common.base.header.BaseHeader;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AccountService;
import com.cgzd.domain.account.service.kts.backend.user.LoginService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
@Api(value = "账户服务")
public class AccountController extends BaseHeader {

    @Autowired
    private AccountService accountService;


    @PostMapping("/get/appUser/v1")
    public BaseResponse<AppUserInfoVo> getAppUserInfo(@RequestBody AppUserInfoDto dto) {
        return BaseResponse.success(accountService.getAppUserInfo(dto));
    }

    @PostMapping("/add/appUser/v1")
    public BaseResponse<Integer> addAppUserInfo(@RequestBody AppUserInfoDto appUserInfo) {
        return BaseResponse.success(accountService.addAppUserInfo(appUserInfo));
    }

    /**
     * 更新或者保存用户信息
     */
    @PostMapping("/saveOrUpdate/v1")
    public BaseResponse<AppUserInfoVo> saveOrUpdate(@RequestBody AppUserInfoDto dto) {
        log.info("account服务更新或者保存用户信息 -> {}", JSONObject.toJSONString(dto));
        return accountService.saveOrUpdate(dto);
    }

    /**
     * 更新用户基本信息
     *
     * @param appUserBaseInfoDto
     * @return
     */
    @PostMapping("/update/user/v1")
    public BaseResponse updateUserInfo(@RequestBody @Validated AppUserBaseInfoDto appUserBaseInfoDto) {
        return accountService.updateUserInfo(appUserBaseInfoDto);
    }

    /**
     * 根据openId获取是否绑定手机号
     */
    @GetMapping("/findPhoneNumBindStatus/v1")
    public BaseResponse<Boolean> findPhoneNumBindStatus(@RequestParam("openId") String openId) {
        log.info("account服务根据openId获取是否绑定手机号 openId -> {}", openId);
        return accountService.findPhoneNumBindStatus(openId);
    }

    /**
     * 用户绑定手机号码
     */
    @PostMapping("/bindPhoneNum/v1")
    public BaseResponse<AppUserInfoVo> bindPhoneNum(@RequestBody AppUserInfoDto dto) {
        log.info("account服务用户绑定手机号码 phoneNumber -> {}", JSON.toJSONString(dto));
        return accountService.bindPhoneNum(dto);
    }

    /**
     * 根据用户id集合获取用户信息
     */
    @GetMapping("/findAppUserInfoByUserIdList/v1")
    public BaseResponse<List<AppUserInfoVo>> findAppUserInfoByUserIdList(@RequestParam("userIds") List<Long> userIds) {
        log.info("account服务根据用户id集合获取用户信息 userIds -> {}", userIds);
        return accountService.findAppUserInfoByUserIdList(userIds);
    }

    /**
     * 根据id查询用户信息
     *
     * @param userId 用户id
     * @return 用户信息
     */
    @GetMapping("/get/appUserInfo/v1")
    BaseResponse<AppUserBaseVo> getAppUserInfoByUserId(@RequestHeader(value = "userId") Long userId) {
        return accountService.getAppUserInfoByUserId(userId);
    }

    /**
     * crm系统创建的用户信息同步
     */
    @PostMapping("/registerAppUserInfoByCRM/v1")
    public BaseResponse<AppUserInfoVo> registerAppUserInfoByCRM(@RequestBody AppUserInfoDto dto) {
        log.info("account服务crm系统创建的用户信息同步 dto -> {}", JSON.toJSONString(dto));
        return accountService.registerAppUserInfoByCRM(dto);
    }

    /**
     * 代理商预制订单时创建APP用户信息
     */
    @PostMapping("/registerAppUserInfoByAgent/v1")
    public BaseResponse<AppUserInfoVo> registerAppUserInfoByAgent(@RequestBody AppUserInfoDto dto) {
        log.info("代理商预制订单时创建APP用户信息 dto -> {}", JSON.toJSONString(dto));
        return accountService.registerAppUserInfoByAgent(dto);
    }

    /**
     * 根据手机号查询用户信息
     *
     * @param phone 手机号
     * @return 用户信息
     */
    @GetMapping("/getByPhone/v1")
    BaseResponse<AppUserInfoVo> getAppUserByPhone(@RequestParam("phone") String phone) {
        return accountService.getAppUserByPhone(phone);
    }

    /**
     * 根据手机号或姓名精确查询用户信息
     *
     * @param phoneOrName 手机号或姓名
     * @return 用户信息
     */
    @GetMapping("/getByPhoneOrName/v1")
    BaseResponse<List<AppUserInfoVo>> getAppUserByPhoneOrName(@RequestParam("phoneOrName") String phoneOrName) {
        return accountService.getAppUserByPhoneOrName(phoneOrName);
    }

    /**
     * 查询app用户字典
     *
     * @param name 用户id列表
     * @return app用户列表
     */
    @GetMapping("/get/getAppUsers/v1")
    BaseResponse<List<AppUserDictVo>> getAppUsers(@RequestParam(value = "name", required = false) String name) {
        return accountService.getAppUsers(name);
    }

    /**
     * APP用户注销
     *
     * @return 返回操作结果
     */
    @GetMapping("/get/logout/v1")
    public BaseResponse logout() {
        String userId = getHeaderUserId();
        return accountService.logout(userId);
    }

    /**
     * APP用户根据userId查询信息
     *
     * @param userId 用户id
     * @return 返回用户信息
     */
    @GetMapping("/get/byUserId/v1/{userId}")
    public BaseResponse<AppUserInfoVo> byUserId(@PathVariable("userId") Long userId) {
        return accountService.byUserId(userId);
    }

    /**
     * @description: 通过opendId查询用户
     * @author cgzd
     * @date 2022/3/8 15:24
     * @version 1.0
     */
    @PostMapping("/getUserByOpenId/v1")
    public BaseResponse<AppUserInfoVo> getUserByOpenId(@RequestBody AppUserInfoDto dto) {
        log.info("微信通过openID查询参数 -> {}", JSONObject.toJSONString(dto));
        return accountService.getUserByOpenId(dto);
    }


    /**
     * 微信扫码手机号码
     */
    @PostMapping("/bindWechaTPhoneNum/v1")
    public BaseResponse<AppUserInfoVo> bindWechaTPhoneNum(@RequestBody AppUserInfoDto dto) {
        log.info("account服务用户绑定手机号码 phoneNumber -> {}", JSONObject.toJSONString(dto));
        return accountService.bindWechaTPhoneNum(dto);
    }

    /**
     * @Description 根据用户Id查询数据库中是否存在该用户
     * @param: userId
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<java.util.Map>
     * @Author: hongyu.guo
     * @Date: 2022/2/23 10:04
     */
    @GetMapping("/get/getCount/{userId}")
    public BaseResponse<Map<String, Integer>> getCountByUserId(@PathVariable("userId") Long userId) {
        return accountService.getCountByUserId(userId);
    }

    /**
     * APP用户根据userId获取用户账户余额
     *
     * @param userId 用户id
     * @return 返回用户信息
     */
    @ApiOperation(value = "APP用户根据userId获取用户账户余额", notes = "APP用户根据userId获取用户账户余额")
    @GetMapping("/balance/byUserId/v1/{userId}")
    public BaseResponse<AppUserBalanceVo> balanceByUserId(@PathVariable("userId") Long userId) {
        log.info("APP用户根据userId获取用户账户余额：{}", userId);
        return accountService.balanceByUserId(userId);
    }

    @ApiOperation(value = "APP用户订单消费余额", notes = "APP用户订单消费余额")
    @PostMapping("/balance/consume/v1/")
    public BaseResponse<Boolean> balanceConsume(@RequestBody @Validated SysAccountUserBalanceDTO userBalanceDTO) {
        log.info("APP用户订单消费余额：{}", JSON.toJSONString(userBalanceDTO));
        return accountService.balanceConsume(userBalanceDTO);
    }

    @Autowired
    private LoginService loginService;


    /**
     * @description: 获取登录信息
     * @author cgzd
     * @date 2022/3/7 15:10
     * @version 1.0
     */
    @PostMapping("/getKtsUserInfo/v1")
    public BaseResponse<AppUserInfoVo> getKtsUserInfo(@RequestBody AppUserInfoDto dto) {
        return loginService.getKtsUserInfo(dto);
    }

}
