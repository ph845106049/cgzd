package com.cgzd.domain.account.controller.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserMeditationRecordsDto;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsSumVo;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsUserMeditationRecordsService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.function.Supplier;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
@RestController
@Slf4j
@RequestMapping("/ktsUserMeditationRecords")
public class KtsUserMeditationRecordsController {

    @Resource
    private KtsUserMeditationRecordsService ktsUserMeditationRecordsService;

    /**
     * 根据id查询
     *
     * @param id id
     * @return success or error
     */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<KtsUserMeditationRecordsVo> getKtsUserMeditationRecordsById(@PathVariable("id") Integer id) {
        log.info("get kts_user_meditation_records by id, id = {}", id);
        return result(() -> BaseResponse.success(ktsUserMeditationRecordsService.getKtsUserMeditationRecordsById(id)));
    }

    /**
     * h5-我的记录
     */
    @GetMapping("/my/records")
    public BaseResponse<PageInfo<KtsUserMeditationRecordsItemVo>> myRecords(@RequestHeader("userDataUuid") Integer uuid,
                                                                            @RequestParam(required = false) Integer pageNum,
                                                                            @RequestParam(required = false) Integer pageSize) {
        pageNum = pageNum == null ? 1 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;
        KtsUserMeditationRecordsDto dto = KtsUserMeditationRecordsDto.builder().uuid(uuid).pageNum(pageNum)
                .pageSize(pageSize).orderBy("updated_at desc").build();
        return result(() -> BaseResponse.success(ktsUserMeditationRecordsService.myRecords(dto)));
    }

    /**
     * 用户播放时长统计
     */
    @GetMapping("/my/index")
    public BaseResponse<KtsUserMeditationRecordsSumVo> sum(@RequestHeader("userDataUuid") Integer uuid) {
        return result(() -> BaseResponse.success(ktsUserMeditationRecordsService.sum(uuid)));
    }

    /**
     * h5-更新收听时长
     *
     * @param listenTimeLong 时长
     * @param id             冥想id
     */
    @PutMapping("/updateListenTime/v1/{id}")
    public <T> BaseResponse<T> updateListenTime(@RequestHeader("userDataUuid") Integer uuid,
                                                @RequestParam Integer listenTimeLong, @PathVariable("id") Integer id) {
        log.info("update listen time, uuid = {}, listenTimeLong = {}, meditationId = {}", uuid, listenTimeLong, id);
        return result(() -> {
            ktsUserMeditationRecordsService.updateListenTime(uuid, listenTimeLong, id);
            return BaseResponse.success();
        });
    }

    /**
     * 删除播放记录
     *
     * @param id 冥想id
     */
    @DeleteMapping("delete/v1/{id}")
    public <T> BaseResponse<T> delete(@RequestHeader("userDataUuid") Integer uuid, @PathVariable("id") Integer id) {
        log.info("delete meditation records, uuid = {}, meditationId = {}", uuid, id);
        return result(() -> {
            ktsUserMeditationRecordsService.delete(uuid, id);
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
