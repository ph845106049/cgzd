package com.cgzd.common.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysStudentNameCardDto implements Serializable {

    private static final long serialVersionUID = 6692195355311985343L;
    /**
     * 重写id  防止long类型前端精度丢失
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;
    /**
     * 学员姓名
     */
    @NotBlank(message = "学员姓名不能为空")
    private String fullName;

    /**
     * 证件类型：0：身份证 1：其他 2:护照
     */
    @NotNull(message = "证件类型不能为空")
    private Integer cardType;

    /**
     * 证件号码
     */
    @NotBlank(message = "证件号码不能为空")
    private String cardId;


}
