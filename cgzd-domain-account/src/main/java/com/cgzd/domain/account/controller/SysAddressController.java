package com.cgzd.domain.account.controller;

import com.cgzd.common.account.vo.AddressVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author suoyb
 * @version 1.0
 * @ClassName: AddressController
 * @description: 地址
 * @date 2021/11/19 13:49
 */
@RestController
@RequestMapping("/sys/address")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SysAddressController {

    private final AddressService addressService;

    /**
     * @description: 根据学员ID获取学员所有地址
     * @author suoyb
     * @date 2021/11/19 14:09
     * @version 1.0
     */
    @GetMapping("/list/v1")
    public BaseResponse<List<AddressVO>> getAddressList(@RequestParam("id")String userId) {
        return BaseResponse.success(addressService.getAddressList(userId));
    }

    /**
     * @description: 根据学员ID获取学员所有地址
     * @author suoyb
     * @date 2021/11/19 14:09
     * @version 1.0
     */
    @GetMapping("/getPhoneNumber/v1")
    public BaseResponse<String> getPhoneNumber(@RequestParam("id")String id) {
        return BaseResponse.success(addressService.getPhoneNumber(id));
    }
}
