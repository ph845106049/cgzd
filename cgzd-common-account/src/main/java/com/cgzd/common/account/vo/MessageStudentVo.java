package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageStudentVo implements Serializable {

    private static final long serialVersionUID = -7870246190614278368L;
    /**
     * 学员id
     */
    private String id;

    /**
     * 用户id
     */
    private String userId;

    /**
     * 学员姓名
     */
    private String fullName;

    /**
     * 学员昵称
     */
    private String nickName;

    /**
     * 学员姓名(昵称)
     */
    private String jointName;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 脱敏手机号
     */
    private String phoneNumber;

    /**
     * 性别 - 1:男、2:女、3:未知
     */
    private Integer sex;

}
