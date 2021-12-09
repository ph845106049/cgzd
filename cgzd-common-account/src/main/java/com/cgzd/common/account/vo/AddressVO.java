package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @description: vo
 * @author suoyb
 * @date 2021/11/19 15:15
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressVO implements Serializable {
	private static final long serialVersionUID = 1L;

	//主键ID
	private String id;
	//联系人
	private String userName;
	//手机号码
	private String phoneNumber;
	//脱敏手机号码
	private String  hidePhoneNumber;
	//省
    private String province;
    //市
    private String city;
    //区
    private String district;
    //街道
    private String town;
	//联系地址
	private String userAddress;
	//是否默认  0:否  1:是 默认0
	private Integer isDefault;

}
