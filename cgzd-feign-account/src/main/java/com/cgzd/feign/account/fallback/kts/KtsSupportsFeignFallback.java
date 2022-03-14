package com.cgzd.feign.account.fallback.kts;

import com.cgzd.common.account.dto.kts.backend.KtsSupportsDto;
import com.cgzd.common.account.dto.kts.backend.KtsSupportsFeignBatchDto;
import com.cgzd.common.account.vo.kts.user.KtsSupportsFeignItemVo;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.kts.KtsSupportsFeign;
import com.cgzd.feign.account.feign.kts.KtsUserDataQueryFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;


/**
 *
 */
@Slf4j
@Component
public class KtsSupportsFeignFallback implements FallbackFactory<KtsSupportsFeign> {

    @Override
    public KtsSupportsFeign create(Throwable throwable) {
        log.error("查询用户点赞信息失败", throwable);
        return new KtsSupportsFeign() {
            @Override
            public BaseResponse<Boolean> checkIfSupport( KtsSupportsDto dto) {
                return null;
            }

            @Override
            public BaseResponse<List<KtsSupportsFeignItemVo>> searchUserSupport(KtsSupportsFeignBatchDto dto) {
                return null;
            }
        };
    }
}
