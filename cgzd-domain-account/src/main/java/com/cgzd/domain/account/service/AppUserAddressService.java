package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.UserAddressDto;
import com.cgzd.common.account.vo.AddressVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.UserAddress;

import java.util.List;

/**
 * 用户地址表
 *
 * @author zxz
 * @date 2021-11-15 16:14:35
 */
public interface AppUserAddressService {

	BaseResponse<Boolean> add(UserAddress userAddress);

	BaseResponse<AddressVO> findById(String id);

	BaseResponse<Boolean> update(UserAddressDto userAddressDTO);

	BaseResponse<List<UserAddress>> list(String sysAppUserId);

	BaseResponse<Boolean> delete(String id);

    BaseResponse<UserAddress> getDefaultAddr();
}
