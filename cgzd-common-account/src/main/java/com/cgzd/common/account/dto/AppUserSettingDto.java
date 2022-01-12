package com.cgzd.common.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.common.account.dto.AppUserSettingDto
 * @Date 2022/1/4 20:30
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppUserSettingDto implements Serializable {

    private static final long serialVersionUID = -8579629517615165399L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 用户id
     */
    @NotNull(message = "userId不能为空")
    private Long userId;

    /**
     * 推送开关 0：关闭  1：开启
     */
    private Integer pushSwitch;

    /**
     * 4G/5G网络下观看开关：0:关闭 1：打开
     */
    private Integer fourFiveLookSwitch;

    /**
     * 4G/5G网络下载开关0：关闭  1：开启
     */
    private Integer fourFiveDownSwitch;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
