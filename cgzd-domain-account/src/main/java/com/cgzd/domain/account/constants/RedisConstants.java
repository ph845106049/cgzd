/**
 * FileName: RedisConstants
 * Author:   lichangtong
 * Date:     2022/3/31 14:50
 * Description: redis 缓存key
 * History:
 */

package com.cgzd.domain.account.constants;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 14:50
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
public class RedisConstants {

    /**
     * 充值商品缓存key
     */
    public static final String CGZD_ACCOUNT_PRODUCT_LIST = "cgzd:account:product:%s:%s:%s:list";
    /**
     * 用户余额充值时用户锁
     */
    public static final String CGZD_ACCOUNT_BALANCE_ORDER_STR = "cgzd:account:balance:%s:%s:str";
    public static final String CGZD_ACCOUNT_ORDER_STR = "cgzd:account:balance:%s:str";
}
