package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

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
public class SysUserInfoDto implements Serializable {

	private static final long serialVersionUID = 8447232546380445739L;

    // 用户账号
    private String userName;

    // 密码
    @NotBlank(message = "请输入密码")
    private String password;

    // 手机号
    private String phoneNum;

    // 验证码
    private String checkCode;

    //登录用户来源 学生、老师、家长、校长、心理老师、咨询师、机构管理员、督导
    private String source;

    // 是否记住我
    private Boolean rememberMe;

}
