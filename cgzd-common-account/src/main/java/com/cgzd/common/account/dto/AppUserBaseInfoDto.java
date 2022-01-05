package com.cgzd.common.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.user.pojo.entity.AppUserBaseInfoDto
 * @Date 2021/9/17 13:50
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class AppUserBaseInfoDto implements Serializable {

    private static final long serialVersionUID = 4038830402182116536L;


    // 用户id
    @NotNull(message = "userId不能为空")
    private Long userId;

    // 用户昵称
    private String nickName;


    // 手机号码
    private String phoneNumber;

    // 用户性别（1男 2女 3未知 ）
    private String sex;

    // 头像地址
    private String avatar;

}
