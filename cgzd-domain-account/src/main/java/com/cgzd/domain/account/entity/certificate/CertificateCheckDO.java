package com.cgzd.domain.account.entity.certificate;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author : fht
 * @date : 2021/12/16 11:13
 * @description : 结业证书审核 - DO
 */
@Data
public class CertificateCheckDO implements Serializable {

    private static final long serialVersionUID = -1393392198414710414L;

    /**
     * ID
     */
    private Long id;

    /**
     * app用户id
     */
    private Long appUserId;

    /**
     * 姓名
     */
    private String fullName;

    /**
     * 身份证
     */
    private String cardId;

    /**
     * 身份证正面
     */
    private String front;

    /**
     * 身份证背面
     */
    private String back;

    /**
     * 状态 审核中：1，驳回：2，审核成功：3
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否删除 0:正常 1:删除 默认0
     */
    private Integer isDel;

    /**
     * 创建人 - ID
     */
    private Long createUser;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改人 - ID
     */
    private Long updateUser;

    /**
     * 修改时间
     */
    private Date updateTime;

}