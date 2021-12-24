package com.cgzd.domain.account.service;


import com.cgzd.common.account.dto.SysUserAgentChangePasswordDto;
import com.cgzd.common.account.dto.SysUserAgentDto;
import com.cgzd.common.account.vo.SysUserAgentItemVo;
import com.cgzd.common.account.vo.SysUserAgentVo;
import com.cgzd.common.account.vo.SysUserDictVo;

import java.util.List;

/**
 * <p>
 * 代理商用户 服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
public interface SysUserAgentService {

    /**
    * 根据id查询代理商用户信息
    * @param id 代理商用户id
    * @return SysUserAgent
    */
    SysUserAgentVo getSysUserAgentById(Long id);

    /**
    * 创建代理商用户
    * @param dto 创建dto
    */
    void createSysUserAgent(SysUserAgentDto dto);

    /**
    * 更新代理商用户
    * @param dto 封信dto
    */
    void updateSysUserAgent(SysUserAgentDto dto);

    /**
    * 根据id删除代理商用户
    * @param id 代理商用户id
    */
    void deleteSysUserAgentById(Long id);

    /**
    * 根据账号查询代理商用户信息

    * @param account account
    * @return 代理商用户信息
    */
    SysUserAgentVo getByAccount(String account);

    /**
     * 发送验证码
     * @param phone 手机号
     */
    void sendValidCode(String phone);

    /**
     * 修改密码
     * @param dto dto
     */
    void changePassword(SysUserAgentChangePasswordDto dto);

     /**
     * 获取当前登录人信息
     *
     * @return SysUserAgentVo
     */
    SysUserAgentVo getCurrentUserInfo();

    List<SysUserDictVo> getAgentUserDicts(String name);

    /**
     * 根据id列表查询代理商用户
     *
     * @param agentUserIds agentUserIds
     */
    List<SysUserDictVo> getUserNames(List<Long> agentUserIds);
}
