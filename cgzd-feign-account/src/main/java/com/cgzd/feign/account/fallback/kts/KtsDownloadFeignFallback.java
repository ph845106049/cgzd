package com.cgzd.feign.account.fallback.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsFeignItemVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.kts.KtsDownloadFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import java.util.List;


/**
 *
 */
@Slf4j
@Component
public class KtsDownloadFeignFallback implements FallbackFactory<KtsDownloadFeign> {

    @Override
    public KtsDownloadFeign create(Throwable throwable) {
        log.error("查询用户下载信息失败", throwable);
        return new KtsDownloadFeign() {
            @Override
            public BaseResponse<Boolean> checkIfDownload(@Valid KtsUserDownloadsDto dto) {
                return null;
            }

            @Override
            public BaseResponse<List<KtsUserDownloadsFeignItemVo>> searchUserDownload(KtsUserDownloadsBatchDto dto) {
                return null;
            }
        };
    }
}
