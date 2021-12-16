package com.cgzd.common.account.vo.certificate;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author : fht
 * @date : 2021/12/16 14:27
 * @description : 结业证书审核 - VO
 */
@Data
public class CertificateCheckVO implements Serializable {

    private static final long serialVersionUID = -6140178674842284399L;


    /**
     * ID
     */
    private String id;

    /**
     * app用户id
     */
    private String appUserId;

    /**
     * 手机号
     */
    private String phone;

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
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}