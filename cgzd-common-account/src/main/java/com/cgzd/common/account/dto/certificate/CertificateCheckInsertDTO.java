package com.cgzd.common.account.dto.certificate;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author : fht
 * @date : 2021/12/16 14:13
 * @description : 结业证书审核 - InsertDTO
 */
@Data
public class CertificateCheckInsertDTO implements Serializable {

    private static final long serialVersionUID = -2759862480361591338L;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名 不能为空！")
    private String fullName;

    /**
     * 身份证
     */
    @NotBlank(message = "身份证 不能为空！")
    private String cardId;

    /**
     * 身份证正面
     */
    @NotBlank(message = "身份证正面 不能为空！")
    private String front;

    /**
     * 身份证背面
     */
    @NotBlank(message = "身份证背面 不能为空！")
    private String back;

}