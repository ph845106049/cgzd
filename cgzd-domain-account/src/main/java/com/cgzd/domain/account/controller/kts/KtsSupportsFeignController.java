package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.backend.KtsSupportsDto;
import com.cgzd.common.account.vo.kts.user.KtsSupportsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsSupportsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.function.Supplier;

/**
 * <p>
 * 用户点赞前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@RestController
@Slf4j
@RequestMapping("/ktsSupports/feign")
public class KtsSupportsFeignController {

    @Resource
    private KtsSupportsService ktsSupportsService;

    /**
     * 查询用户是否点赞
     *
     */
    @PostMapping("/checkIfSupport/v1")
    public BaseResponse<Boolean> checkIfSupport(@RequestBody @Valid KtsSupportsDto dto) {
        log.info("check if support, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> BaseResponse.success(ktsSupportsService.checkIfSupport(dto)));
    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
