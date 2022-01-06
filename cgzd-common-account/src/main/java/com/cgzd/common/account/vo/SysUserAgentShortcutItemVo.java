package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * 代理商用户快捷方式itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-31
 */
@Data
@Accessors(chain = true)
public class SysUserAgentShortcutItemVo {
    private static final long serialVersionUID = 1L;

    /**
    * 快捷方式ID
    */
    @LongToString
    private Long id;

    /**
    * 代理商用户ID
    */
    @LongToString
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

}
