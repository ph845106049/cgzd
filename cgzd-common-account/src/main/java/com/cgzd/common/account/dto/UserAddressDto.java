package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;


/**
 *
 * @author zxz
 * @date 2021-11-15 16:14:35
 */
@Data
@NoArgsConstructor
public class UserAddressDto implements Serializable {

	private static final long serialVersionUID = 5363147503205150172L;
	//主键ID
	@NotBlank(message = "ID不能为空")
	private String id;
	//app用户id
	private String appUserId;
	//联系人
	private String userName;
	//手机号码
	private String phoneNumber;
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
	private Boolean isDefault;
	//是否删除 0:正常 1:删除 默认0
	private Boolean isDel;
	//更新用户ID
	private String updateUser;
	//更新时间
	private Date updateTime;

}
