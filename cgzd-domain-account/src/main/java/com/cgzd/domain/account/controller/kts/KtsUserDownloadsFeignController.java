package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.vo.kts.user.KtsDownloadBatchVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsFeignItemVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsUserDownloadsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * <p>
 * 用户下载前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@RestController
@Slf4j
@RequestMapping("/ktsUserDownloads/feign")
public class KtsUserDownloadsFeignController {

    @Resource
    private KtsUserDownloadsService ktsUserDownloadsService;

    /**
     * 查询用户是否下载
     */
    @PostMapping("/checkIfDownload/v1")
    public BaseResponse<Boolean> checkIfDownload(@RequestBody @Valid KtsUserDownloadsDto dto) {
        log.info("check if download, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> BaseResponse.success(ktsUserDownloadsService.checkIfDownload(dto)));
    }

    /**
     * 批量查询用户下载记录
     */
    @PostMapping("/checkIfDownloadBatch/v1")
    public BaseResponse<List<KtsUserDownloadsFeignItemVo>> searchUserDownload(@RequestBody @Valid KtsUserDownloadsBatchDto dto) {
        log.info("check if download batch, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> BaseResponse.success(ktsUserDownloadsService.searchUserDownload(dto)));
    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
