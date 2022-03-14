package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsFeignBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsSupportsDto;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsFeignItemVo;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsItemVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsCollectionsService;
import com.cgzd.domain.account.service.kts.KtsSupportsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * <p>
 * 用户收藏前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@RestController
@Slf4j
@RequestMapping("/ktsCollections/feign")
public class KtsCollectionsFeignController {

    @Resource
    private KtsCollectionsService ktsCollectionsService;

    /**
     * 查询用户是否收藏
     */
    @PostMapping("/checkIfCollect/v1")
    public BaseResponse<Boolean> checkIfCollect(@RequestBody @Valid KtsCollectionsDto dto) {
        log.info("check if collect, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> BaseResponse.success(ktsCollectionsService.checkIfCollect(dto)));
    }

    /**
     * 批量查询用户是否收藏
     */
    @PostMapping("/searchUserCollect/v1")
    public BaseResponse<List<KtsCollectionsFeignItemVo>> searchUserCollect(@RequestBody @Valid KtsCollectionsFeignBatchDto dto) {
        log.info("check if collect batch, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> BaseResponse.success(ktsCollectionsService.searchUserCollect(dto)));
    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
