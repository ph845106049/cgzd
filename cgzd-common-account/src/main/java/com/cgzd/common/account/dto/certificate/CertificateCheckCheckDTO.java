package com.cgzd.common.account.dto.certificate;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author : fht
 * @date : 2021/12/16 17:33
 * @description : 结业证书审核 - CheckDTO
 */
@Data
public class CertificateCheckCheckDTO implements Serializable {

    private static final long serialVersionUID = 5996098697464637636L;


    /**
     * ID
     */
    @NotNull(message = "ID 不能为空！")
    private Long id;

    /**
     * 状态 审核中：1，驳回：2，审核成功：3
     */
    @NotNull(message = "状态 不能为空！")
    private Integer status;

    /**
     * 备注
     */
    private String remark;

}