package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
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
public class SysUserAgentChangePasswordDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户账号(手机号)
    */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^[1]\\d{10}$", message = "手机号格式错误")
    private String phone;

    /**
    * 验证码
    */
    @NotBlank(message = "验证码不能为空")
    private String checkCode;

    /**
    * 新密码
    */
    @NotBlank(message = "新密码不能为空")
    @Length(min = 6, max = 16, message = "密码长度必须为6~16位")
    private String password;

    /**
    * 再次输入的新密码
    */
    @NotBlank(message = "确认密码不能为空")
    @Length(min = 6, max = 16, message = "密码长度必须为6~16位")
    private String password2;

}
