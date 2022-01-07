package com.cgzd.domain.account.entity.certificate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author : fht
 * @date : 2022/1/7 11:18
 * @description : 结业证书审核消息 - DO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateCheckMsgDO implements Serializable {

    private static final long serialVersionUID = 6886041160428040076L;


    /**
     * 类型 -  3：实名认证 - 通过 ，4：实名认证 - 不通过
     */
    private Integer type;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 用户类型 1:学员 2：代理商学员 3：班主任 4：销售顾问 5：代理商
     */
    private Integer userType;

    /**
     * 用户名称
     */
    private String userName;

}