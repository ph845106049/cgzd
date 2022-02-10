package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.vo.certificate.CertificateCheckInfoVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.CertificateCheckFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author : fht
 * @date : 2022/1/19 16:15
 * @description : CertificateCheckFeignFallback
 */
@Slf4j
@Component
public class CertificateCheckFeignFallback implements FallbackFactory<CertificateCheckFeign> {

    @Override
    public CertificateCheckFeign create(Throwable throwable) {

        log.error("CertificateCheckFeign Error: {}", throwable.getMessage());

        return new CertificateCheckFeign() {
            @Override
            public BaseResponse<CertificateCheckInfoVO> findByUserId(Long userId) {
                return null;
            }
        };
    }

}
