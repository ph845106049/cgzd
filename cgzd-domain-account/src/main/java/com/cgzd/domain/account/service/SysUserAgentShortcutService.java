package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.SysUserAgentShortcutDto;
import com.cgzd.common.account.vo.SysUserAgentShortcutItemVo;
import com.cgzd.common.account.vo.SysUserAgentShortcutVo;

import java.util.List;

/**
 * <p>
 * 代理商用户快捷方式 服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-31
 */
public interface SysUserAgentShortcutService {

    /**
    * 根据id查询代理商用户快捷方式信息
    * @param id 代理商用户快捷方式id
    * @return SysUserAgentShortcut
    */
    SysUserAgentShortcutVo getSysUserAgentShortcutById(Long id);

    /**
    * 创建代理商用户快捷方式
    * @param dto 创建dto
    */
    void createSysUserAgentShortcut(SysUserAgentShortcutDto dto);

    /**
    * 根据id删除代理商用户快捷方式
    * @param id 代理商用户快捷方式id
    */
    void deleteSysUserAgentShortcutById(Long id);

    /**
    * 查询当前用户所有快捷方式列表

    * @return List<SysUserAgentShortcutItemVo>
    */
    List<SysUserAgentShortcutItemVo> getShortcutsByCurrentUser();

}
