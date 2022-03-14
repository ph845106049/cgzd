package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsUserDownloadsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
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
@RequestMapping("/ktsUserDownloads")
public class KtsUserDownloadsController {

    @Resource
    private KtsUserDownloadsService ktsUserDownloadsService;

    /**
    * 根据id查询用户下载

    * @param id id
    * @return success or error
    */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<KtsUserDownloadsVo> getKtsUserDownloadsById(@PathVariable("id") Integer id) {
        log.info("get kts_user_downloads by id, id = {}", id);
        return result(() -> BaseResponse.success(ktsUserDownloadsService.getKtsUserDownloadsById(id)));
    }

    /**
    * 创建用户下载

    * @param dto dto
    * @return success or error
    */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createKtsUserDownloads(@RequestBody @Valid KtsUserDownloadsDto dto) {
        log.info("create a kts_user_downloads, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            ktsUserDownloadsService.createKtsUserDownloads(dto);
            return BaseResponse.success();
        });
    }

    /**
    * 更新用户下载

    * @param dto dto
    * @return success or error
    */
    @PutMapping("/update/v1")
    public <T> BaseResponse<T> updateKtsUserDownloads(@RequestBody @Valid KtsUserDownloadsDto dto) {
        log.info("update a kts_user_downloads, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            ktsUserDownloadsService.updateKtsUserDownloads(dto);
            return BaseResponse.success();
        });
    }

    /**
    * 根据id删除用户下载

    * @param id id
    * @return success or error
    */
    @DeleteMapping("delete/v1/{id}")
    public <T> BaseResponse<T> deleteKtsUserDownloads(@PathVariable("id") Integer id) {
        log.info("delete a kts_user_downloads, id = {}", id);
        return result(() -> {
            ktsUserDownloadsService.deleteKtsUserDownloadsById(id);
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
