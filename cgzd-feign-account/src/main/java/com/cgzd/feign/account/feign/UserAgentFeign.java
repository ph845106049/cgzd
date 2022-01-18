package com.cgzd.feign.account.feign;

import com.cgzd.common.account.dto.SysUserAgentDto;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.vo.SysUserAgentVo;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserInfoResultVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.UserAgentFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author haoran.wu
 * @Date 2021-11-22
 */
@FeignClient(value = "cgzd-account", fallbackFactory = UserAgentFeignFallback.class, path = "/sysUserAgent", contextId = "userAgent")
public interface UserAgentFeign {

    /**
     * 根据账号查询代理商用户信息
     *
     * @param account account
     * @return success or error
     */
    @GetMapping("/getByAccount/v1")
    BaseResponse<SysUserAgentVo> getByAccount(@RequestParam("account") String account);

    /**
    * 创建代理商用户（已有用户不再处理）

    * @param dto dto
    * @return success or error
    */
    @PostMapping("/create/v1")
    <T> BaseResponse<T> createSysUserAgent(@RequestBody SysUserAgentDto dto);

    /**
     * 根据id查询代理商用户
     *
     * @param id id
     * @return success or error
     */
    @GetMapping("/get/v1/{id}")
    BaseResponse<SysUserAgentVo> getSysUserAgentById(@PathVariable("id") Long id);

    /**
     * 根据id列表查询代理商用户
     */
    @GetMapping("/getUserNames/v1")
    BaseResponse<List<SysUserDictVo>> getUserNames(@RequestParam("agentUserIds") List<Long> agentUserIds);

    /**
     * 根据用户名获取 教育云pc用户登录信息
     * @param dto
     * @return
     */
    @PostMapping("/get/EduxlysysUser/v1")
    public SysUserInfoResultVo getEduxlySysUserInfo(@RequestBody SysUserInfoDto dto);

}
