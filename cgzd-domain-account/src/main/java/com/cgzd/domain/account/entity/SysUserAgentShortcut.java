package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 代理商用户快捷方式实体类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-31
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysUserAgentShortcut implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 快捷方式ID
    */
    private Long id;

    /**
    * 代理商用户ID
    */
    private Long userId;

    /**
    * 快捷方式名称
    */
    private String name;

    /**
    * 快捷方式编码(作为唯一标识)
    */
    private String code;

    /**
    * 快捷方式图标地址
    */
    private String image;

    /**
    * 快捷方式链接地址
    */
    private String url;

    /**
    * 删除标志（0代表存在 1代表删除）
    */
    private Boolean isDel;

}
