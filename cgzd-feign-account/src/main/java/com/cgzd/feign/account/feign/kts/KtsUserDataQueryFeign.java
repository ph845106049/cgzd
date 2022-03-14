package com.cgzd.feign.account.feign.kts;

import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.kts.KtsUserDataQueryFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/9
 * com.cgzd.domain.account.controller.api.kts.user.KtsUserDataQueryApiController
 */
@FeignClient(value = "cgzd-account", fallbackFactory = KtsUserDataQueryFeignFallback.class, path = "/account/api/kts/userdata", contextId = "KtsUserDataQueryFeign")
public interface KtsUserDataQueryFeign {

    @GetMapping("/list/userData/baseInfosByUuIds")
    BaseResponse<List<KtsUserDataBaseInfoVo>> getUserDataBaseInfoByUuids(@RequestParam("uuids")Collection<Integer> uuids);

    @GetMapping("/getUserDataBaseInfoByUesrId")
    BaseResponse<KtsUserDataBaseInfoVo> getUserDataBaseInfoByUesrId(@RequestParam("userId") Integer userId,@RequestParam("source") String source);
}
