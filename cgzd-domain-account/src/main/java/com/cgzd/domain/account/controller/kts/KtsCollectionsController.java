package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsSearchDto;
import com.cgzd.common.account.enums.kts.TargetTypeEnum;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsCollectionsService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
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
@RequestMapping("/ktsCollections")
public class KtsCollectionsController {

    @Resource
    private KtsCollectionsService ktsCollectionsService;

    /**
     * 根据id查询用户收藏
     *
     * @param id id
     * @return success or error
     */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<KtsCollectionsVo> getKtsCollectionsById(@PathVariable("id") Integer id) {
        log.info("get kts_collections by id, id = {}", id);
        return result(() -> BaseResponse.success(ktsCollectionsService.getKtsCollectionsById(id)));
    }

    /**
     * 我的收藏
     */
    @PostMapping("/myCollection/v1")
    public BaseResponse<PageInfo<KtsCollectionsItemVo>> myCollection(@RequestHeader("userDataUuid") Integer uuid,
                                                                     @RequestBody @Valid KtsCollectionsSearchDto dto) {
        log.info("get my collections, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        if (StringUtils.isEmpty(dto.getTargetType())) {
            dto.setTargetType(TargetTypeEnum.ARTICLE.getCode());
        }
        dto.setUuid(uuid).setOrderBy("id desc");
        return result(() -> BaseResponse.success(ktsCollectionsService.myCollection(dto)));
    }

    /**
     * 添加收藏
     */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createKtsCollections(@RequestHeader("userDataUuid") Integer uuid,
                                                    @RequestBody @Valid KtsCollectionsDto dto) {
        log.info("create kts_collections, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> {
            ktsCollectionsService.createKtsCollections(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 取消收藏
     */
    @PostMapping("cancelCollect/v1")
    public <T> BaseResponse<T> cancelCollect(@RequestHeader("userDataUuid") Integer uuid,
                                             @RequestBody @Valid KtsCollectionsDto dto) {
        log.info("cancel support, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> {
            ktsCollectionsService.cancelCollect(dto);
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
