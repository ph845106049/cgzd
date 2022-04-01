package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 用户账户和币充值产品
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SysAccountProduct implements Serializable {
    /**
     * 主键
     */
    private Long id;

    /**
     * 产品id
     */
    private Integer productId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 单价
     */
    private Integer price;

    /**
     * 兑换比例
     */
    private Integer exchangeRadio;

    /**
     * 权重排序 值越大越靠前
     */
    private Integer weight;

    /**
     * 是否删除 0 否 1 是
     */
    private Integer isDel;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    private Long createUserId;

    /**
     * 修改人
     */
    private Long updateUserId;

    /**
     * 备注
     */
    private String remark;

    private static final long serialVersionUID = 1L;
}