package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 代理商用户VO类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
@Data
@Accessors(chain = true)
public class SysUserAgentVo {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID
    */
    @LongToString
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime loginDate;

    /**
    * 创建人-ID
    */
    @LongToString
    private Long createUser;

    /**
    * 创建时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
    * 修改人-ID
    */
    @LongToString
    private Long updateUser;

    /**
    * 修改时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

}
