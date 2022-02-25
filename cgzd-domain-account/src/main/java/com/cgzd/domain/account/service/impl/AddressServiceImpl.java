package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.vo.AddressVO;
import com.cgzd.common.util.log.LogPrint;
import com.cgzd.domain.account.mapper.primary.AddressMapper;
import com.cgzd.domain.account.mapper.primary.AppUserAddressMapper;
import com.cgzd.domain.account.entity.UserAddress;
import com.cgzd.domain.account.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author suoyb
 * @description: 地址实现类
 * @version 1.0
 * @ClassName: AddressServiceImpl
 * @date 2021/11/19 14:05
 */
@Service
public class AddressServiceImpl implements AddressService {

    @Resource
    private AddressMapper addressMapper;
    @Autowired
    private AppUserAddressMapper appUserAddressMapper;

    @Override
    @LogPrint
    public List<AddressVO> getAddressList(String userId) {
        List<AddressVO> addressList = addressMapper.getAddressList(userId);
        if (CollectionUtils.isEmpty(addressList)) {
            return new ArrayList<>();
        }
        return addressList.stream().map( e ->{
            e.setHidePhoneNumber(e.getPhoneNumber().replaceAll("(\\d{3})\\d*(\\d{4})", "$1****$2"));
            e.setPhoneNumber("");
            return e;
        }).collect(Collectors.toList());
    }

    @Override
    public String getPhoneNumber(String id) {
        UserAddress userAddress = appUserAddressMapper.findById(id);
        if(null != userAddress){
            return userAddress.getPhoneNumber();
        }
        return "";
    }
}
