package com.cgzd.domain.account.service;




import com.cgzd.common.account.vo.AddressVO;

import java.util.List;

public interface AddressService {

    /**
     * @description: 根据学员ID获取学员所有地址
     * @author suoyb
     * @date 2021/11/19 14:21
     * @version 1.0
     */
    List<AddressVO> getAddressList(String userId);

    String getPhoneNumber(String id);
}
