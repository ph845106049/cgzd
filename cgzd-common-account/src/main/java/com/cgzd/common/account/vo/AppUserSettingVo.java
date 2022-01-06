package com.cgzd.common.account.vo;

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
 * @ClassName com.cgzd.common.account.dto.AppUserSettingDto
 * @Date 2022/1/4 20:30
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppUserSettingVo implements Serializable {


    private static final long serialVersionUID = -427690855162084076L;
    /**
     * 主键
     */
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 推送开关 0：关闭  1：开启
     */
    private int pushSwitch;

    /**
     * 4G/5G网络下观看开关：0:关闭 1：打开
     */
    private int fourFiveLookSwitch;

    /**
     * 4G/5G网络下载开关0：关闭  1：开启
     */
    private int fourFiveDownSwitch;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
