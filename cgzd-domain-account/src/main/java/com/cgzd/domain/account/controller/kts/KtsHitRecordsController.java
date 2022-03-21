package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.KtsHitRecordsDto;
import com.cgzd.common.account.vo.kts.user.KtsHitRecordsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsHitRecordsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.function.Supplier;

/**
 * <p>
 * 用户点击记录前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-18
 */
@RestController
@Slf4j
@RequestMapping("/ktsHitRecords")
public class KtsHitRecordsController {

    @Resource
    private KtsHitRecordsService ktsHitRecordsService;

    /**
    * 根据id查询用户点击记录

    * @param id id
    * @return success or error
    */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<KtsHitRecordsVo> getKtsHitRecordsById(@PathVariable("id") Integer id) {
        log.info("get kts_hit_records by id, id = {}", id);
        return result(() -> BaseResponse.success(ktsHitRecordsService.getKtsHitRecordsById(id)));
    }

    /**
    * 创建用户点击记录

    * @param dto dto
    * @return success or error
    */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createKtsHitRecords(@RequestBody @Valid KtsHitRecordsDto dto) {
        log.info("create a kts_hit_records, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            ktsHitRecordsService.createKtsHitRecords(dto);
            return BaseResponse.success();
        });
    }

    /**
    * 更新用户点击记录

    * @param dto dto
    * @return success or error
    */
    @PutMapping("/update/v1")
    public <T> BaseResponse<T> updateKtsHitRecords(@RequestBody @Valid KtsHitRecordsDto dto) {
        log.info("update a kts_hit_records, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            ktsHitRecordsService.updateKtsHitRecords(dto);
            return BaseResponse.success();
        });
    }

    /**
    * 根据id删除用户点击记录

    * @param id id
    * @return success or error
    */
    @DeleteMapping("delete/v1/{id}")
    public <T> BaseResponse<T> deleteKtsHitRecords(@PathVariable("id") Integer id) {
        log.info("delete a kts_hit_records, id = {}", id);
        return result(() -> {
            ktsHitRecordsService.deleteKtsHitRecordsById(id);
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
