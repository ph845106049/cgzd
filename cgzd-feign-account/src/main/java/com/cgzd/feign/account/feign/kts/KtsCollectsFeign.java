package com.cgzd.feign.account.feign.kts;

import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.kts.KtsCollectsFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author wuhaoran
 */
@FeignClient(value = "cgzd-account", fallbackFactory = KtsCollectsFeignFallback.class, path = "/ktsCollections/feign", contextId = "ktsCollects")
public interface KtsCollectsFeign {

    /**
     * 查询用户是否收藏
     */
    @PostMapping("/checkIfCollect/v1")
    BaseResponse<Boolean> checkIfCollect(@RequestBody @Valid KtsCollectionsDto dto);
}
