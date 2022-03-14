package com.cgzd.feign.account.feign.kts;

import com.cgzd.common.account.vo.kts.userdata.feign.UserPhoneVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.KtsUserQueryFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Set;

/**
 * @author wangnan
 * @create 2022/2/9
 * com.cgzd.domain.account.controller.api.kts.user.UserQueryApiController#getUserPhoneInfoListByUserIds(java.util.Set)
 */
@FeignClient(value = "cgzd-account", fallbackFactory = KtsUserQueryFeignFallback.class, path = "/account/api/kts/userdata", contextId = "KtsUserQueryFeign")
public interface KtsUserQueryFeign {

    /**
     * 根据用户id集合批量获得用户手机号信息
     * @param userIds
     * @return
     */
    @PostMapping("/batch/get/userPhoneInfo/ByIds")
     BaseResponse<List<UserPhoneVo>> getUserPhoneInfoListByUserIds(@RequestBody Set<Integer> userIds);
}
