package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * <p>
 * 代理商用户Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
@Data
@Accessors(chain = true)
public class SysUserAgentDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID
    */
    private Long userId;

    /**
    * 用户账号
    */
    @NotBlank(message = "账户名不能为空")
    private String account;

    /**
    * 用户名称
    */
    @NotBlank(message = "用户名不能为空")
    private String userName;

    /**
    * 用户昵称
    */
    private String nickName;

    /**
    * 用户邮箱
    */
    private String email;

    /**
    * 手机号码
    */
    private String phone;

    /**
    * 用户性别（1男 2女 3未知）
    */
    private String sex;

    /**
    * 头像地址
    */
    private String avatar;

    /**
    * 密码
    */
    private String password;

    /**
    * 备注
    */
    private String remark;

    /**
    * 帐号状态（1正常 0停用）
    */
    private Boolean status;

    /**
    * 最后登录IP
    */
    private String loginIp;

    /**
    * 最后登录时间
    */
    private LocalDateTime loginDate;

}
