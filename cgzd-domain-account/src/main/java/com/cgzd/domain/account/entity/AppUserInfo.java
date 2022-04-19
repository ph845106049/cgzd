package com.cgzd.domain.account.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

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
@AllArgsConstructor
@Builder
public class AppUserInfo implements Serializable {

	private static final long serialVersionUID = 6734385118070411731L;

    // 用户id
    private Long userId;

    // 部门id
    private Long deptId;

    // 用户账号
    private String username;

    // 用户姓名
    private String fullName;

    // 用户昵称
    private String nickName;

    // 用户类型（0手机号登录用户 1微信登录用户 2用户名密码用户 3crm新增的用户）
    private String userType;

    // 用户邮箱
    private String email;

    // 手机号码
    private String phoneNumber;

    // 用户性别（1男 2女 3未知 ）
    private String sex;

    // 头像地址
    private String avatar;

    // 密码
    private String password;

    // 微信用户唯一标识(同一应用)
    private String openId;

    //微信用户唯一标识(扫码)
    private String scanOpenId;

    //微信用户唯一标识(公众号)
    private String tencentOpenId;

    // 微信用户唯一标识(不同应用)
    private String unionId;

    // 用户省份
    private String province;

    // 用户城市
    private String city;

    // 帐号状态（0正常 1停用）
    private Boolean status;

    // 删除标志（0代表存在 1代表删除）
    private Boolean isDel;

    // 备注
    private String remark;

    // 最后登录IP
    private String loginIp;

    // 最后登录时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date loginDate;

    // 创建者
    private String createUser;

    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    // 更新者
    private String updateUser;

    // 更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 冗余字段
     *
     * 证件类型：0：身份证 1：其他 2:护照
     */
    private Integer cardType ;

    /**
     * 冗余字段
     * <p>
     * 证件号码
     */
    private String cardId;
    /**
     * 用户余额
     */
    private Long balance;

    /**
     * 当前用户余额 乐观锁处理
     */
    private Long nowBlance;
}
