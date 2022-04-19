/**
 * FileName: SysAccountProductVO
 * Author:   lichangtong
 * Date:     2022/3/31 14:12
 * Description: 用户充值商品VO
 * History:
 */

package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 14:12
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@NoArgsConstructor
public class SysAccountProductVO implements Serializable {

    /**
     * id
     */
    @LongToString
    private Long id;
    /**
     * 产品id
     */
    private String productId;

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
     * 备注
     */
    private String remark;
}
