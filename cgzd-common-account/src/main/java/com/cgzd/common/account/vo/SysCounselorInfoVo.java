package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 顾问信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysCounselorInfoVo {

    /**
     * 用户id
     */
    private Long UserId;

    /**
     * 顾问id
     */
    private Long counselorId;
    /**
     * 顾问名称
     */
    private String counselorName;
    /**
     * 联系电话
     */
    private String contactsPhone;
    /**
     * 企业微信
     */
    private String enterpriseWechat;

    /**
     * 微信二维码
     */
    private String wechatQrCode;
}
