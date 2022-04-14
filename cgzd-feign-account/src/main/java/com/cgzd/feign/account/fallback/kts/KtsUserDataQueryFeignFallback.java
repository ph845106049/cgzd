package com.cgzd.feign.account.fallback.kts;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.feign.user.UserDataSearchParam;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.kts.KtsUserDataQueryFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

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
public class KtsUserDataQueryFeignFallback implements FallbackFactory<KtsUserDataQueryFeign> {

    @Override
    public KtsUserDataQueryFeign create(Throwable e) {
        log.error("请求查询教育心理云用户信息-userData错误", e);
        return new KtsUserDataQueryFeign() {
            @Override
            public BaseResponse<List<KtsUserDataBaseInfoVo>> getUserDataBaseInfoByUuids(Collection<Integer> uuids) {
                 final String methodName = "getUserDataBaseInfoByUuids";
                 String errorDesc = String.format("调用%s失败",methodName);
                String errorMsg = format("[%s] [异常]", methodName);
                log.error(errorMsg, e);
                return BaseResponse.error(CodeConsEnum.ERROR_CODE.getCode(),errorDesc);
            }

            @Override
            public BaseResponse<KtsUserDataBaseInfoVo> getUserDataBaseInfoByUesrId(Integer userId, String source) {
                final String methodName = "getUserDataBaseInfoByUesrId";
                String errorDesc = String.format("调用%s失败",methodName);
                String errorMsg = format("[%s] [异常]", methodName);
                log.error(errorMsg, e);
                return BaseResponse.error(CodeConsEnum.ERROR_CODE.getCode(),errorDesc);
            }

            /**
             * 获得userData表的uuid字段集合
             *
             * @param searchParam
             * @return
             */
            @Override
            public BaseResponse<PageResult<Integer>> searchUserDataUuidByCondition(UserDataSearchParam searchParam) {
                final String methodName = "searchUserDataUuidByCondition";
                String errorDesc = String.format("调用%s失败",methodName);
                String errorMsg = format("[%s] [异常]", methodName);
                log.error(errorMsg, e);
                return BaseResponse.error(CodeConsEnum.ERROR_CODE.getCode(),errorDesc);
            }
        };
    }
}
