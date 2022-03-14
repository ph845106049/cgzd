package com.cgzd.feign.account.feign.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsFeignItemVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.kts.KtsDownloadFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * @author wuhaoran
 */
@FeignClient(value = "cgzd-account", fallbackFactory = KtsDownloadFeignFallback.class, path = "/ktsUserDownloads/feign", contextId = "ktsDownloads")
public interface KtsDownloadFeign {

    /**
     * 查询用户是否下载
     */
    @PostMapping("/checkIfDownload/v1")
    BaseResponse<Boolean> checkIfDownload(@RequestBody @Valid KtsUserDownloadsDto dto);

    /**
     * 批量查询用户下载记录
     */
    @PostMapping("/checkIfDownloadBatch/v1")
    BaseResponse<List<KtsUserDownloadsFeignItemVo>> searchUserDownload(@RequestBody KtsUserDownloadsBatchDto dto);

}
