package com.cgzd.feign.account.feign;

import com.cgzd.common.account.vo.certificate.CertificateCheckInfoVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.CertificateCheckFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author : fht
 * @date : 2022/1/19 16:13
 * @description : 结业证书审核 - CertificateCheckFeign
 */
@FeignClient(value = "cgzd-account", contextId = "certificate-check", fallbackFactory = CertificateCheckFeignFallback.class)
public interface CertificateCheckFeign {

    /**
     * 用户结业证书审核信息查询 - 根据 appUserID 查询
     *
     * @param userId
     * @return
     */
    @GetMapping(value = "/certificate/check/findByUserId/v1")
    BaseResponse<CertificateCheckInfoVO> findByUserId(@RequestParam(value = "userId") Long userId);

}