package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class AppUserBaseVo {

    /**
     * 用户id
     */
    @LongToString
    private Long userId;

    /**
     * 用户账号
     */
    private String username;

    /**
     * 用户昵称
     */
    private String nickName;
    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 手机号码
     */
    private String phoneNumber;

    /**
     * 用户性别（1男 2女 3未知 ）
     */
    private String sex;

    /**
     * 头像地址
     */
    private String avatar;

    /**
     * 证件类型：0：身份证 1：其他 2:护照
     */
    private Integer cardType ;
    /**
     * 证件号码
     */
    private String cardId;

    /**
     * 用户真实姓名
     */
    private String fullName ;

}
