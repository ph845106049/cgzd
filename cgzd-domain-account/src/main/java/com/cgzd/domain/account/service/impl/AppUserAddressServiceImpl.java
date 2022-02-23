package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.dto.UserAddressDto;
import com.cgzd.common.account.vo.AddressVO;
import com.cgzd.common.base.header.BaseHeader;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.common.util.log.LogPrint;
import com.cgzd.domain.account.mapper.AppUserAddressMapper;
import com.cgzd.domain.account.entity.UserAddress;
import com.cgzd.domain.account.service.AppUserAddressService;
import com.cgzd.domain.account.service.UniqueService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 用户地址表
 *
 * @author zxz
 * @date 2021-11-15 16:14:35
 */
@Service
public  class AppUserAddressServiceImpl extends BaseHeader implements AppUserAddressService {

	@Autowired
	private AppUserAddressMapper appUserAddressMapper;

	private static final Integer ZERO = 0;
	@Resource
	private UniqueService uniqueService;
	@Override
	@LogPrint
	public BaseResponse<Boolean> add(UserAddress userAddress) {
		Boolean isDefault = userAddress.getIsDefault();
        String sysAppUserId = userAddress.getSysAppUserId();
        String userId = getHeaderUserId();
        userAddress.setAppUserId(userId);
        if(StringUtils.isNotBlank(sysAppUserId)){
            userAddress.setAppUserId(sysAppUserId);
        }
		userAddress.setCreateUser(userId);
		String id = String.valueOf(uniqueService.getSnowKey());
		userAddress.setId(id);
		userAddress.setCreateTime(new Date());
		userAddress.setIsDefault(null);
		List<UserAddress> list = appUserAddressMapper.list(userAddress);
        userAddress.setIsDel(false);
        if (CollectionUtils.isEmpty(list)){
            userAddress.setIsDefault(true);
		}else if(isDefault!=null && isDefault == true){
			UserAddressDto dto = new UserAddressDto();
			dto.setIsDefault(false);
			dto.setAppUserId(userId);
			appUserAddressMapper.update(dto);
			userAddress.setIsDefault(true);
		}else {
			userAddress.setIsDefault(false);
		}
		return BaseResponse.success(appUserAddressMapper.add(userAddress) > ZERO);
	}

	@Override
	@LogPrint
	public BaseResponse<AddressVO> findById(String id) {
        AddressVO vo = new AddressVO();
        UserAddress userAddress = appUserAddressMapper.findById(id);
        BeanUtils.copyProperties(userAddress, vo);
        if(userAddress.getIsDefault() == true){
        	vo.setIsDefault(1);
		}else {
        	vo.setIsDefault(0);
		}
        return BaseResponse.success(vo);
	}

	@Override
	@LogPrint
	public BaseResponse<Boolean> update(UserAddressDto userAddressDTO) {
		String userId = getHeaderUserId();
    	userAddressDTO.setUpdateUser(userId);
		userAddressDTO.setUpdateTime(new Date());
		Boolean isDefault = userAddressDTO.getIsDefault();
		//设置默认选中时将其他默认地址修改为非默认
		if(isDefault != null && isDefault) {
			UserAddressDto dto = new UserAddressDto();
			dto.setIsDefault(false);
			dto.setAppUserId(userId);
			appUserAddressMapper.update(dto);
		}
		return BaseResponse.success(appUserAddressMapper.update(userAddressDTO) > ZERO);
	}

	@Override
	@LogPrint
	public BaseResponse<List<UserAddress>> list(String sysAppUserId) {
		String userId = getHeaderUserId();
        UserAddress userAddress = new UserAddress();
        userAddress.setAppUserId(userId);
        if(StringUtils.isNotBlank(sysAppUserId)){
            userAddress.setAppUserId(sysAppUserId);
        }
        List<UserAddress> list = appUserAddressMapper.list(userAddress);
        Optional.ofNullable(list).orElse(new ArrayList<>()).forEach(a -> {
            a.setPhoneNumber(a.getPhoneNumber().replaceAll("(\\d{3})\\d*(\\d{4})", "$1****$2"));
        });
        return BaseResponse.success(list);
	}

	@Override
	@LogPrint
	public BaseResponse<Boolean> delete(String id) {
		String userId = getHeaderUserId();
		UserAddress userAddress = appUserAddressMapper.findById(id);
		if (!ObjectUtils.isEmpty(userAddress)){
			//如果删除默认地址，则将列表第一个设为默认；
			if(userAddress.getIsDefault()) {
                UserAddress addr = new UserAddress();
                addr.setAppUserId(userId);
                addr.setIsDefault(false);
				List<UserAddress> list = appUserAddressMapper.list(addr);
				if (!CollectionUtils.isEmpty(list)) {
					UserAddress address = list.get(ZERO);
					UserAddressDto dto = new UserAddressDto();
					dto.setIsDefault(true);
					dto.setId(address.getId());
					appUserAddressMapper.update(dto);
				}
			}
			UserAddressDto dto = new UserAddressDto();
			dto.setIsDel(true);
			dto.setId(id);
			return BaseResponse.success(appUserAddressMapper.update(dto) > ZERO);
		}
		return BaseResponse.success(false);
	}

    @Override
    public BaseResponse<UserAddress> getDefaultAddr() {
		String userId = getHeaderUserId();
        return BaseResponse.success(appUserAddressMapper.getDefaultAddr(userId));
    }

}
