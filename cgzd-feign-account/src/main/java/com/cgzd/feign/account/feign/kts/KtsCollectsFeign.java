package com.cgzd.feign.account.feign.kts;

import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsFeignBatchDto;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsFeignItemVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.kts.KtsCollectsFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * @author wuhaoran
 */
@FeignClient(value = "cgzd-account", fallbackFactory = KtsCollectsFeignFallback.class, path = "/ktsCollections/feign", contextId = "ktsCollects")
public interface KtsCollectsFeign {

    /**
     * 查询用户是否收藏
     */
    @PostMapping("/checkIfCollect/v1")
    BaseResponse<Boolean> checkIfCollect(@RequestBody KtsCollectionsDto dto);

    /**
     * 批量查询用户是否收藏
     */
    @PostMapping("/searchUserCollect/v1")
    BaseResponse<List<KtsCollectionsFeignItemVo>> searchUserCollect(@RequestBody KtsCollectionsFeignBatchDto dto);
}
