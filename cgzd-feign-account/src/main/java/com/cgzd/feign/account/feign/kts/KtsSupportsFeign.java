package com.cgzd.feign.account.feign.kts;

import com.cgzd.common.account.dto.kts.backend.KtsSupportsDto;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.kts.KtsSupportsFeignFallback;
import com.cgzd.feign.account.fallback.kts.KtsUserDataQueryFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author wuhaoran
 */
@FeignClient(value = "cgzd-account", fallbackFactory = KtsSupportsFeignFallback.class, path = "/ktsSupports/feign", contextId = "ktsSupports")
public interface KtsSupportsFeign {

    /**
     * 查询用户是否点赞
     */
    @PostMapping("/checkIfSupport/v1")
    BaseResponse<Boolean> checkIfSupport(@RequestBody @Valid KtsSupportsDto dto);
}
