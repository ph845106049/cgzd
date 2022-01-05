package com.cgzd.domain.account.controller;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.SysUserAgentChangePasswordDto;
import com.cgzd.common.account.dto.SysUserAgentDto;
import com.cgzd.common.account.vo.SysUserAgentItemVo;
import com.cgzd.common.account.vo.SysUserAgentVo;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.SysUserAgentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * <p>
 * 代理商用户前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
@RestController
@Slf4j
@RequestMapping("/sysUserAgent")
public class SysUserAgentController {

    @Resource
    private SysUserAgentService sysUserAgentService;

    /**
     * 根据id查询代理商用户
     *
     * @param id id
     * @return success or error
     */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<SysUserAgentVo> getSysUserAgentById(@PathVariable("id") Long id) {
        log.info("get sys_user_agent by id, id = {}", id);
        return result(() -> BaseResponse.success(sysUserAgentService.getSysUserAgentById(id)));
    }

    /**
     * 获取当前登录人信息
     *
     * @return SysUserAgentVo
     */
    @GetMapping("/getCurrentUserInfo/v1")
    public BaseResponse<SysUserAgentVo> getCurrentUserInfo() {
        log.info("get sys current agent user info");
        return result(() -> BaseResponse.success(sysUserAgentService.getCurrentUserInfo()));
    }

    /**
     * 根据账号查询代理商用户信息
     *
     * @param account account
     * @return success or error
     */
    @GetMapping("/getByAccount/v1")
    public BaseResponse<SysUserAgentVo> getByAccount(String account) {
        log.info("get sys_user_agent by account, id = {}", account);
        return result(() -> BaseResponse.success(sysUserAgentService.getByAccount(account)));
    }

    /**
     * 创建代理商用户（已有用户不再处理）-feign调用
     *
     * @param dto dto
     * @return success or error
     */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createSysUserAgent(@RequestBody @Valid SysUserAgentDto dto) {
        log.info("create a sys_user_agent, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            sysUserAgentService.createSysUserAgent(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 发送验证码
     *
     * @param phone 手机号
     * @return success or error
     */
    @GetMapping("/sendValidCode/v1")
    public <T> BaseResponse<T> sendValidCode(@RequestParam String phone) {
        return result(() -> {
            sysUserAgentService.sendValidCode(phone);
            return BaseResponse.success();
        });
    }

    /**
     * 验证码修改密码
     *
     * @param dto dto
     * @return success or error
     */
    @PostMapping("/changePassword/v1")
    public <T> BaseResponse<T> changePassword(@RequestBody @Valid SysUserAgentChangePasswordDto dto) {
        log.info("create a sys_user_agent, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            sysUserAgentService.changePassword(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 更新代理商用户
     *
     * @param dto dto
     * @return success or error
     */
    @PutMapping("/update/v1")
    public <T> BaseResponse<T> updateSysUserAgent(@RequestBody @Valid SysUserAgentDto dto) {
        log.info("update a sys_user_agent, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            sysUserAgentService.updateSysUserAgent(dto);
            return BaseResponse.success();
        });
    }


    /**
     * 根据id列表查询代理商用户
     */
    @GetMapping("/getUserNames/v1")
    public BaseResponse<List<SysUserDictVo>> getUserNames(@RequestParam("agentUserIds") List<Long> agentUserIds) {
        return result(() -> BaseResponse.success(sysUserAgentService.getUserNames(agentUserIds)));
    }

    /**
     * 根据id删除代理商用户
     *
     * @param id id
     * @return success or error
     */
    @DeleteMapping("delete/v1/{id}")
    public <T> BaseResponse<T> deleteSysUserAgent(@PathVariable("id") Long id) {
        log.info("delete a sys_user_agent, id = {}", id);
        return result(() -> {
            sysUserAgentService.deleteSysUserAgentById(id);
            return BaseResponse.success();
        });

    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
