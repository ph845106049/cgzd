package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.vo.AddressVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.AddressFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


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
public class AddressFeignFallback implements FallbackFactory<AddressFeign> {

    @Override
    public AddressFeign create(Throwable throwable) {
        log.error("请求用户中心出错: {}", throwable.getMessage());
        return new AddressFeign() {
            @Override
            public BaseResponse<AddressVO> detail(String id) {
                return null;
            }
        };
    }
}
