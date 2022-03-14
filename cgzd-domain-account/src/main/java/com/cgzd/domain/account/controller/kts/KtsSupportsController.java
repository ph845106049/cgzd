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
@RequestMapping("/ktsSupports")
public class KtsSupportsController {

    @Resource
    private KtsSupportsService ktsSupportsService;

    /**
     * 根据id查询用户点赞
     *
     * @param id id
     * @return success or error
     */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<KtsSupportsVo> getKtsSupportsById(@PathVariable("id") Integer id) {
        log.info("get kts_supports by id, id = {}", id);
        return result(() -> BaseResponse.success(ktsSupportsService.getKtsSupportsById(id)));
    }

    /**
     * 用户点赞
     */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createKtsSupports(@RequestHeader("userDataUuid") Integer uuid,
                                                 @RequestBody @Valid KtsSupportsDto dto) {
        log.info("create support, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> {
            ktsSupportsService.createKtsSupports(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 取消点赞
     */
    @PostMapping("cancelSupport/v1")
    public <T> BaseResponse<T> cancelSupport(@RequestHeader("userDataUuid") Integer uuid,
                                             @RequestBody @Valid KtsSupportsDto dto) {
        log.info("cancel support, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> {
            ktsSupportsService.cancelSupport(dto);
            return BaseResponse.success();
        });

    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
