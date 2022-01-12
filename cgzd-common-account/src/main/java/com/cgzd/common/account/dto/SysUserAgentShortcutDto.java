package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 * 代理商用户快捷方式Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-31
 */
@Data
@Accessors(chain = true)
public class SysUserAgentShortcutDto {
    private static final long serialVersionUID = 1L;

    /**
    * 快捷方式名称
    */
    @NotBlank(message = "快捷方式名称不能为空")
    private String name;

    /**
    * 快捷方式编码(作为唯一标识)
    */
    @NotBlank(message = "快捷方式编码不能为空")
    private String code;

    /**
    * 快捷方式图标地址
    */
    @NotBlank(message = "快捷方式图标地址不能为空")
    private String image;

    /**
    * 快捷方式链接地址
    */
    @NotBlank(message = "快捷方式链接地址不能为空")
    private String url;

}
