package com.cgzd.feign.account.feign;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.vo.SysAccountProductVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.AccountProductFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/4/1 14:00
 * @Description <用户账户充值产品>
 * @Copyright <成功之道>
 */
@FeignClient(value = "cgzd-account", fallbackFactory = AccountProductFeignFallback.class, path = "/accountProduct", contextId = "accountProduct")
public interface AccountProductFeign {
    @PostMapping("/product/list/v1")
    BaseResponse<List<SysAccountProductVO>> accountProductList(SysAccountProductDTO sysAccountProductDTO);
}
