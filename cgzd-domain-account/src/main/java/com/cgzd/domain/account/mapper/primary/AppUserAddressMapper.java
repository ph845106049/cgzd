package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.UserAddressDto;
import com.cgzd.domain.account.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户地址表
 *
 * @author zxz
 * @email 1198193379@qq.com
 * @date 2021-11-15 16:14:35
 */
@Mapper
public interface AppUserAddressMapper {

	int add(UserAddress userAddress);

	UserAddress findById(String id);

	int update(UserAddressDto userAddressDTO);

	List<UserAddress> list(UserAddress userAddress);

	UserAddress getDefaultAddr(String userId);
}
