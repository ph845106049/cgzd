package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.user.pojo.entity.AppUserBalanceVo
 * @Date 2021/9/17 13:50
 * @Description <App 用户余额>
 * @Copyright <成功之道>
 */
@Data
@NoArgsConstructor
public class AppUserBalanceVo implements Serializable {

    /**
     * 用户id
     */
    @LongToString
    private Long userId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 账户余额
     */
    private Long balance;

}
