package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.UserAddressDto;
import com.cgzd.common.account.vo.AddressVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.UserAddress;
import com.cgzd.domain.account.service.AppUserAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zxz
 * @date 2021/11/15
 * @description 用户地址控制层
 */
@RestController
@RequestMapping("/app/address")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppUserAddressController {

    private final AppUserAddressService appUserAddressService;


    /**
     * @description 新增用户地址
     * @author zxz
     * @param userAddress
     * @updateTime 2021/11/15
     * @return
     */
    @PostMapping("/add/v1")
    public BaseResponse<Boolean> add(@RequestBody @Validated UserAddress userAddress) {
    	return appUserAddressService.add(userAddress);
    }

    /**
     * @description 修改用户地址
     * @author zxz
     * @param userAddressDTO
     * @updateTime 2021/11/15
     * @return
     */
    @PostMapping("/update/v1")
    public BaseResponse<Boolean> update(@RequestBody @Validated UserAddressDto userAddressDTO) {
    	return appUserAddressService.update(userAddressDTO);
    }

    /**
     * @description 用户地址详情
     * @author zxz
     * @param id
     * @updateTime 2021/11/15
     * @return
     */
    @GetMapping("/detail/v1")
    public BaseResponse<AddressVO> detail(@RequestParam("id")String id) {
    	return appUserAddressService.findById(id);
    }

    /**
     * @description 获取用户收货手机号
     * @author zxz
     * @param id
     * @updateTime 2021/11/15
     * @return
     */
    @GetMapping("/getPhoneNum/v1")
    public BaseResponse<String> getPhoneNum(@RequestParam("id")String id) {
        BaseResponse<AddressVO> response = appUserAddressService.findById(id);
        AddressVO data = response.getData();
        return BaseResponse.success(data.getPhoneNumber());
    }

    /**
     * @description 用户地址列表
     * @author zxz
     * @updateTime 2021/11/15
     * @return
     */
    @GetMapping("/list/v1")
    public BaseResponse<List<UserAddress>> list(String sysAppUserId) {
    	return appUserAddressService.list(sysAppUserId);
    }

    /**
     * @description 删除用户地址
     * @author zxz
     * @param id
     * @updateTime 2021/11/15
     * @return
     */
    @GetMapping("/delete/v1")
    public BaseResponse<Boolean> delete(@RequestParam("id")String id) {
    	return appUserAddressService.delete(id);
    }

    /**
     * @description 获取用户默认收货地址
     * @author zxz
     * @updateTime 2021/11/15
     * @return
     */
    @GetMapping("/getDefaultAddr/v1")
    public BaseResponse<UserAddress> getDefaultAddr() {
        return appUserAddressService.getDefaultAddr();
    }
}
