/**
 * FileName: SysAccountUserBalanceDTO
 * Author:   lichangtong
 * Date:     2022/3/31 15:18
 * Description:
 * History:
 */

package com.cgzd.common.account.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 15:18
 * @Description <消费支付消息，和币充值处理>
 * @Copyright <成功之道>
 */
@Data
@ToString
public class SysAccountUserBalanceDTO implements Serializable {
    /**
     * 订单号
     */
    @NotNull(message = "订单号不能为空")
    @JsonProperty("mainId")
    @JSONField(name = "mainId")
    private Long orderId;

    /**
     * 用户编号
     */
    @NotNull(message = "用户userId不能为空")
    private Long userId;

    /**
     * 消费金额 单位是分
     */
    @NotNull(message = "消费金额不能为空")
    @Min(0)
    private Long payAmount;

    /**
     * 消费状态 1:待支付  2:支付中 3:支付成功 4:支付失败
     */
    private Integer payStatus;

    /**
     * 消费时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    /**
     * IOS 订单ID
     */
    private String iosOrderId;

}
