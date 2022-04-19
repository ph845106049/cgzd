package com.cgzd.domain.account.entity;

import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 用户账户消费流水
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SysAccountBalance implements Serializable {
    /**
     * 主键
     */
    private Long id;

    /**
     * 流水号
     */
    private Long serialId;

    /**
     * 订单号
     */
    private Long orderId;

    /**
     * 用户编号
     */
    private Long userId;

    /**
     * 消费金额
     */
    private Long payAmount;

    /**
     * 消费状态 1:待支付  2:支付中 3:支付成功 4:支付失败
     */
    private Integer payStatus;

    /**
     * 消费类型 1:余额和币
     */
    private Integer payType;

    /**
     * 资金来源类型 1收 2 支
     */
    private Integer sourceType;

    /**
     * 创建日期
     */
    private LocalDateTime createTime;

    /**
     * 更新日期
     */
    private LocalDateTime updateTime;

    /**
     * 消费时间
     */
    private LocalDateTime payTime;

    /**
     * 备注
     */
    private String remark;

    private static final long serialVersionUID = 1L;

    /**
     * SysAccountBalance 生成方法
     * @param userBalanceDTO
     * @param userId
     * @param snowId
     * @return
     */
    public static  SysAccountBalance initSysAccountBalance(SysAccountUserBalanceDTO userBalanceDTO, Long userId,
                                                           Long snowId){
        return SysAccountBalance.builder()
                .serialId(snowId)
                .orderId(userBalanceDTO.getOrderId())
                .userId(userId)
                .payAmount(userBalanceDTO.getPayAmount())
                .payStatus(userBalanceDTO.getPayStatus())
                .payTime(userBalanceDTO.getPayTime())
                .sourceType(1)
                .createTime(LocalDateTime.now())
                .build();
    }
}