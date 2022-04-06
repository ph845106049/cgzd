package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.dto.sysuser.SysUserSearchParamDto;
import com.cgzd.common.account.vo.KtsUsersVO;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserInfoResultVo;
import com.cgzd.common.account.vo.SysUserItemVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.SysUserInfo;
import com.cgzd.domain.account.service.AccountService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * <p>
 * 中台用户控制端
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
@RestController
@Slf4j
@RequestMapping("/account")
public class SysUserController {

    @Autowired
    private AccountService accountService;


    @PostMapping("/get/sysUser/v1")
    public SysUserInfoResultVo getSysUserInfo(@RequestBody SysUserInfoDto dto){
        return accountService.getSysUserInfo(dto);
    }

    @PostMapping("/get/sysUsers/v1")
    BaseResponse<List<SysUserItemVo>> getSysUserByUserIds(@RequestBody List<Long> userIds){
        return accountService.getSysUserByIds(userIds);
    }

    /**
     * 根据手机号查询用户信息
     * @param phone
     * @return
     */
    @GetMapping("/get/sysUser/byphone/v1")
    BaseResponse<SysUserInfo> getSysUserByPhone(@RequestParam("phone")String phone){
        return accountService.getSysUserByPhone(phone);
    }

    /**
     * 获取所有中台用户字典（下拉展示）
     * @return 所有用户
     */
    @GetMapping("/get/sysUserDict/v1")
    BaseResponse<List<SysUserDictVo>> getSysUserDicts(){
        return accountService.getSysUserDicts(null);
    }

    /**
     * 获取所有中台用户字典（下拉展示）
     * @return 所有用户
     */
    @GetMapping("/get/sysUserDictByName/v1")
    BaseResponse<List<SysUserDictVo>> getSysUserDicts(@RequestParam(value = "name", required = false) String name){
        return accountService.getSysUserDicts(name);
    }

    /**
     * 获取中台用户和代理商用户字典（下拉展示）
     * @return 所有用户
     */
    @GetMapping("/get/sysAndAgentDictByName/v1")
    BaseResponse<List<SysUserDictVo>> getSysAndAgentUserDicts(@RequestParam(value = "name", required = false) String name){
        return accountService.getSysAndAgentUserDicts(name);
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
     * @Description 批量查询用户名称
     * @param: userIds
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<java.util.List<com.cgzd.common.account.vo.SysUserDictVo>>
     * @Author: hongyu.guo
     * @Date: 2022/4/1 18:05
     */
    @PostMapping("/get/getUsernamesList/v1")
    BaseResponse<List<SysUserDictVo>> getUsernamesList(@RequestBody Set<Long> userIds) {
        ArrayList<Long> userList = Lists.newArrayList(userIds);
        return accountService.getUsernames(userList);
    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }


    /**
     * pc 查询sysUser
     * @return
     */
    @PostMapping("/get/EduxlysysUser/v1")
    public BaseResponse<KtsUsersVO> getEduxlySysUserInfo(@RequestBody SysUserInfoDto dto){
        return BaseResponse.success(accountService.getEduxlySysUserInfo(dto));
    }

    /**
     * 根据身份证获取 教育云用户登录信息
     * @param dto
     * @return
     */
    @PostMapping("/get/getEduxlyIdcardUserInfo/v1")
    public BaseResponse<KtsUsersVO> getEduxlyIdcardUserInfo(@RequestBody SysUserInfoDto dto){
        return BaseResponse.success(accountService.getEduxlyIdcardUserInfo(dto));
    }

    /**
     * 根据手机号获取用户信息
     *
     * @return 返回用户信息
     */
    @GetMapping("/get/getEduxlyPhoneInfo/v1")
    public BaseResponse<KtsUsersVO> getEduxlyPhoneInfo(@RequestParam(value = "phone") String phone, @RequestParam(value = "source") String source) {
        return BaseResponse.success(accountService.getEduxlyPhoneInfo(phone,source));
    }

    @PostMapping("/search/sysUser/v1")
    public  BaseResponse<PageResult<SysUserDictVo>> searchSysUser(@RequestBody @Valid SysUserSearchParamDto searchParamDto){
        BaseResponse<PageResult<SysUserDictVo>> sysUserDictVoPageResult = accountService.searchSysUser(searchParamDto);
        return sysUserDictVoPageResult;
    }
}
