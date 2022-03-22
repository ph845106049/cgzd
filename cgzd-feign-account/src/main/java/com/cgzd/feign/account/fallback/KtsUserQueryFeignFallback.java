package com.cgzd.feign.account.fallback;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.vo.kts.userdata.feign.UserPhoneVo;
import com.cgzd.common.account.vo.kts.userdata.feign.UsersInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.kts.KtsUserQueryFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

import static java.lang.String.format;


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
public class KtsUserQueryFeignFallback implements FallbackFactory<KtsUserQueryFeign> {

    @Override
    public KtsUserQueryFeign create(Throwable e) {
        log.error("请求查询教育心理云用户信息-userData错误", e);
        return new KtsUserQueryFeign() {
            /**
             * 根据用户id集合批量获得用户手机号信息
             *
             * @param userIds
             * @return
             */
            @Override
            public BaseResponse<List<UserPhoneVo>> getUserPhoneInfoListByUserIds(Set<Integer> userIds) {
                final String methodName = "getUserPhoneInfoListByUserIds";
                String errorMessage = methodName.concat(" FeignFallback");
                String errorMsg = format("[%s] [异常]", methodName);
                log.error(errorMsg, e);
                return BaseResponse.error(CodeConsEnum.ERROR_CODE.getCode(),errorMessage);
            }

            /**
             * 根据userId批量获得user信息
             *
             * @param userIds
             * @return
             */
            @Override
            public BaseResponse<List<UsersInfoVo>> getUserInfoListByUserIds(Set<Integer> userIds) {
                final String methodName = "getUserInfoListByUserIds";
                String errorMessage = methodName.concat(" FeignFallback");
                String errorMsg = format("[%s] [异常]", methodName);
                log.error(errorMsg, e);
                return BaseResponse.error(CodeConsEnum.ERROR_CODE.getCode(),errorMessage);
            }
        };
    }
}
