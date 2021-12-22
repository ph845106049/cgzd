package com.cgzd.domain.account.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * 用户地址表
 *
 * @author zxz
 * @date 2021-11-15 16:14:35
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAddress implements Serializable {
	private static final long serialVersionUID = 1L;

	//主键ID
	private String id;
	//app用户id
	private String appUserId;
    //邮寄教材调用时传此用户id
    private String sysAppUserId;
	//联系人
	@NotBlank(message = "联系人不能为空")
	private String userName;
	//手机号码
	@NotBlank(message = "手机号码不能为空")
	private String phoneNumber;
	//省
    @NotBlank(message = "省不能为空")
    private String province;
    //市
    @NotBlank(message = "市不能为空")
    private String city;
    //区
    @NotBlank(message = "区不能为空")
    private String district;
    //街道
    private String town;
	//联系地址
	@NotBlank(message = "联系地址不能为空")
	private String userAddress;
	//是否默认  0:否  1:是 默认0
	private Boolean isDefault;
	//是否删除 0:正常 1:删除 默认0
	private Boolean isDel;
	//创建用户ID
	private String createUser;
	//创建时间
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date createTime;
	//更新用户ID
	private String updateUser;
	//更新时间
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date updateTime;

}
