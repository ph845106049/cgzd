package com.cgzd.feign.account.feign;

import com.cgzd.common.account.dto.SysUserAgentDto;
import com.cgzd.common.account.vo.SysUserAgentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.UserAgentFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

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

}
