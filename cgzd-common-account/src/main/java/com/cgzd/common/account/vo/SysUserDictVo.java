package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.user.pojo.entity.UserInfoDO
 * @Date 2021/9/17 13:50
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@NoArgsConstructor
public class SysUserDictVo {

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
     * 用户手机号
     */
    private String phonenumber;

}
