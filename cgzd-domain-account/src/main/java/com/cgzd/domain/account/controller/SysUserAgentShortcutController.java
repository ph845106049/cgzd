package com.cgzd.domain.account.controller;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.SysUserAgentShortcutDto;
import com.cgzd.common.account.vo.SysUserAgentShortcutItemVo;
import com.cgzd.common.account.vo.SysUserAgentShortcutVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.SysUserAgentShortcutService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * <p>
 * 代理商用户快捷方式前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-31
 */
@RestController
@Slf4j
@RequestMapping("/sysUserAgentShortcut")
public class SysUserAgentShortcutController {

    @Resource
    private SysUserAgentShortcutService sysUserAgentShortcutService;

    /**
    * 根据id查询代理商用户快捷方式

    * @param id id
    * @return success or error
    */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<SysUserAgentShortcutVo> getSysUserAgentShortcutById(@PathVariable("id") Long id) {
        log.info("get sys_user_agent_shortcut by id, id = {}", id);
        return result(() -> BaseResponse.success(sysUserAgentShortcutService.getSysUserAgentShortcutById(id)));
    }
    /**
    * 查询当前用户所有快捷方式列表

    * @return List<SysUserAgentShortcutItemVo>
    */
    @GetMapping("/getByCurrentUser/v1")
    public BaseResponse<List<SysUserAgentShortcutItemVo>> getShortcutsByCurrentUser() {
        log.info("get sys_user_agent_shortcut list by current user");
        return result(() -> BaseResponse.success(sysUserAgentShortcutService.getShortcutsByCurrentUser()));
    }

    /**
    * 创建代理商用户快捷方式

    * @param dto dto
    * @return success or error
    */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createSysUserAgentShortcut(@RequestBody @Valid SysUserAgentShortcutDto dto) {
        log.info("create a sys_user_agent_shortcut, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            sysUserAgentShortcutService.createSysUserAgentShortcut(dto);
            return BaseResponse.success();
        });
    }

    /**
    * 根据id删除代理商用户快捷方式

    * @param id id
    * @return success or error
    */
    @DeleteMapping("delete/v1/{id}")
    public <T> BaseResponse<T> deleteSysUserAgentShortcut(@PathVariable("id") Long id) {
        log.info("delete a sys_user_agent_shortcut, id = {}", id);
        return result(() -> {
            sysUserAgentShortcutService.deleteSysUserAgentShortcutById(id);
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
