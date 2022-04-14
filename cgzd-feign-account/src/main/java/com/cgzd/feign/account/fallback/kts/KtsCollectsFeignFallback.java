package com.cgzd.feign.account.fallback.kts;

import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsFeignBatchDto;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsFeignItemVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.kts.KtsCollectsFeign;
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
public class KtsCollectsFeignFallback implements FallbackFactory<KtsCollectsFeign> {

    @Override
    public KtsCollectsFeign create(Throwable throwable) {
        log.error("查询用户收藏信息失败", throwable);
        return new KtsCollectsFeign() {
            @Override
            public BaseResponse<Boolean> checkIfCollect(KtsCollectionsDto dto) {
                return null;
            }

            @Override
            public BaseResponse<List<KtsCollectionsFeignItemVo>> searchUserCollect(KtsCollectionsFeignBatchDto dto) {
                return null;
            }
        };
    }
}
