package com.cgzd.common.account.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.user.pojo.entity.UserInfoDO
 * @Date 2021/9/17 13:50
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@NoArgsConstructor
public class SysUserInfoVo {

    /**
     * 用户唯一标识
     */
    private String token;
    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 过期时间
     */
    private Long expireTime;

    /**
     * 登录IP地址
     */
    private String ipaddr;
    /**
     * 权限列表
     */
    private List<String> permissions;

    /**
     * 角色列表
     */
    private List<String> roles;


}
