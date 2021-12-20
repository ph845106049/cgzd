package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 代理商用户实体类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysUserAgent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 用户ID
    */
    private Long userId;

    /**
    * 用户账号
    */
    private String account;

    /**
    * 用户名称
    */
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
    * 是否已修改密码
    */
    private Boolean ifChangePassword;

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

    /**
    * 删除标志（0代表存在 1代表删除）
    */
    private Boolean isDel;

    /**
    * 创建人-ID
    */
    private Long createUser;

    /**
    * 创建时间
    */
    private LocalDateTime createTime;

    /**
    * 修改人-ID
    */
    private Long updateUser;

    /**
    * 修改时间
    */
    private LocalDateTime updateTime;

}
