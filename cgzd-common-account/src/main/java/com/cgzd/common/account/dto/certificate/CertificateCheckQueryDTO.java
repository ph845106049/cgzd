package com.cgzd.common.account.dto.certificate;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author : fht
 * @date : 2021/12/16 14:15
 * @description : 结业证书审核 - QueryDTO
 */
@Data
public class CertificateCheckQueryDTO implements Serializable {

    private static final long serialVersionUID = 4682066959188151538L;

    /**
     * 页码
     */
    @NotNull(message = "页码 不能为空！")
    private Integer pageNum;

    /**
     * 分页大小
     */
    @NotNull(message = "分页大小 不能为空！")
    private Integer pageSize;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 姓名
     */
    private String fullName;

    /**
     * 状态 审核中：1，驳回：2，审核成功：3
     */
    private Integer status;

}