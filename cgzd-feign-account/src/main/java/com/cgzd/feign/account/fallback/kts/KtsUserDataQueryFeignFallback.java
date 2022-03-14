package com.cgzd.feign.account.fallback.kts;

import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.kts.KtsUserDataQueryFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;


/**
 * @author zxz
 * @Version v1.0
 * @ClassName
 * @Date 2021/9/29 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@Component
public class KtsUserDataQueryFeignFallback implements FallbackFactory<KtsUserDataQueryFeign> {

    @Override
    public KtsUserDataQueryFeign create(Throwable throwable) {
        log.error("请求查询教育心理云用户信息-userData错误", throwable);
        return new KtsUserDataQueryFeign() {
            @Override
            public BaseResponse<List<KtsUserDataBaseInfoVo>> getUserDataBaseInfoByUuids(Collection<Integer> uuids) {
                return null;
            }

            @Override
            public BaseResponse<KtsUserDataBaseInfoVo> getUserDataBaseInfoByUesrId(Integer userId, String source) {
                return null;
            }
        };
    }
}
