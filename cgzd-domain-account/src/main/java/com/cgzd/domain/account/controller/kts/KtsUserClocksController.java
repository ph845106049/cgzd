package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.h5.KtsUserClocksDto;
import com.cgzd.common.account.vo.kts.user.KtsUserClocksVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.impl.kts.shareimg.service.KtsShareImgService;
import com.cgzd.domain.account.service.kts.KtsUserClocksService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.function.Supplier;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-17
 */
@RestController
@Slf4j
@RequestMapping("/ktsUserClocks")
public class KtsUserClocksController {

    @Resource
    private KtsUserClocksService ktsUserClocksService;
    @Resource
    private KtsShareImgService ktsShareImgService;

    /**
     * h5-打卡墙
     */
    @PostMapping("/getClocks/v1")
    public BaseResponse<KtsUserClocksVo> getClocks(@RequestHeader("userDataUuid") Integer uuid,
                                                   @RequestBody @Valid KtsUserClocksDto dto) {
        log.info("get clocks, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> BaseResponse.success(ktsUserClocksService.getClocks(dto)));
    }

    /**
     * h5-打卡
     *
     * @param dto dto
     * @return success or error
     */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createKtsUserClocks(@RequestHeader("userDataUuid") Integer uuid,
                                                   @RequestBody @Valid KtsUserClocksDto dto) {
        log.info("create a kts_user_clocks, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> {
            ktsUserClocksService.createKtsUserClocks(dto);
            return BaseResponse.success();
        });
    }

    /**
     * h5-生成打卡分享图片
     *
     * @param dto dto
     * @return 图片路径
     */
    @PostMapping("/generateShareImg/v1")
    public BaseResponse<String> generateShareImg(@RequestHeader("userDataUuid") Integer uuid,
                                                   @RequestBody @Valid KtsUserClocksDto dto) {
        log.info("generate share img, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> BaseResponse.success(ktsShareImgService.generateAndUpload(dto)));
    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
