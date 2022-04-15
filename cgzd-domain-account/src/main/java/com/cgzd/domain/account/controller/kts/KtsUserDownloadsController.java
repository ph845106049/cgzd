package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsSearchDto;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsUserDownloadsService;
import com.github.pagehelper.PageInfo;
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
     *
     * @param id id
     * @return success or error
     */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<KtsUserDownloadsVo> getKtsUserDownloadsById(@PathVariable("id") Integer id) {
        log.info("get kts_user_downloads by id, id = {}", id);
        return result(() -> BaseResponse.success(ktsUserDownloadsService.getKtsUserDownloadsById(id)));
    }

    /**
     * h5-我的下载列表
     */
    @PostMapping("/getByPage/v1")
    public BaseResponse<PageInfo<KtsUserDownloadsItemVo>> index(@RequestHeader("userDataUuid") Integer uuid,
                                                                @RequestBody KtsUserDownloadsSearchDto dto) {
        log.info("get download list, parameter = {}", JSONObject.toJSONString(dto));
        dto.setPageNum(dto.getPageNum() == null ? 1 : dto.getPageNum());
        dto.setPageSize(dto.getPageSize() == null ? 10 : dto.getPageSize());
        dto.setUuid(uuid).setOrderBy("created_at desc");
        return result(() -> BaseResponse.success(ktsUserDownloadsService.index(dto)));
    }

    /**
     * h5-保存用户下载历史
     *
     * @param dto dto
     * @return success or error
     */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> store(@RequestHeader("userDataUuid") Integer uuid,
                                     @RequestBody @Valid KtsUserDownloadsDto dto) {
        log.info("create a kts_user_downloads, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> {
            ktsUserDownloadsService.store(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 根据id删除用户下载记录
     *
     * @param id id
     * @return success or error
     */
    @DeleteMapping("delete/v1/{id}")
    public <T> BaseResponse<T> deleteKtsUserDownloads(@RequestHeader("userDataUuid") Integer uuid,
                                                      @PathVariable("id") Integer id) {
        log.info("delete a kts_user_downloads, id = {}, uuid = {}", id, uuid);
        return result(() -> {
            ktsUserDownloadsService.deleteKtsUserDownloadsById(id, uuid);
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
