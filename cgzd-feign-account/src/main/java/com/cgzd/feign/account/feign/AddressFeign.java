package com.cgzd.feign.account.feign;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.vo.*;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.AccountFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zxz
 * @Version v1.0
 * @ClassName
 * @Date 2021/9/29 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@FeignClient(value = "cgzd-account", fallbackFactory = AccountFeignFallback.class, path = "/app/address", contextId = "accountAddress")
public interface AddressFeign {

    /**
     * 根据id查询用户收货地址信息
     * @param id
     * @return 用户收货地址信息
     */
    @GetMapping("/detail/v1")
    BaseResponse<AddressVO> detail(@RequestParam("id")String id);
}
