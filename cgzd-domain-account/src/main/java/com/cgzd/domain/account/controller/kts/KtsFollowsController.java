package com.cgzd.domain.account.controller.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.h5.KtsFollowsDto;
import com.cgzd.common.account.vo.kts.user.KtsFollowsH5Vo;
import com.cgzd.common.account.vo.kts.user.KtsFollowsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.KtsFollowsService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * <p>
 * 关注前端控制器
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
@RestController
@Slf4j
@RequestMapping("/ktsFollows")
public class KtsFollowsController {

    @Resource
    private KtsFollowsService ktsFollowsService;

    /**
     * 根据id查询关注
     *
     * @param id id
     * @return success or error
     */
    @GetMapping("/get/v1/{id}")
    public BaseResponse<KtsFollowsVo> getKtsFollowsById(@PathVariable("id") Integer id) {
        log.info("get kts_follows by id, id = {}", id);
        return result(() -> BaseResponse.success(ktsFollowsService.getKtsFollowsById(id)));
    }

    /**
     * h5-创建关注
     *
     * @param dto dto
     * @return success or error
     */
    @PostMapping("/create/v1")
    public <T> BaseResponse<T> createKtsFollows(@RequestHeader("userDataUuid") Integer uuid,
                                                @RequestBody @Valid KtsFollowsDto dto) {
        log.info("create a kts_follows, uuid = {}, parameter = {}", uuid, JSONObject.toJSONString(dto));
        dto.setUuid(uuid);
        return result(() -> {
            ktsFollowsService.createKtsFollows(dto);
            return BaseResponse.success();
        });
    }

    /**
     * h5-取消关注
     *
     * @param id 被关注人id
     * @return success or error
     */
    @DeleteMapping("delete/v1/{id}")
    public <T> BaseResponse<T> deleteKtsFollows(@RequestHeader("userDataUuid") Integer uuid,
                                                @PathVariable("id") Integer id) {
        log.info("cancel a kts_follows, uuid = {}, id = {}", uuid, id);
        KtsFollowsDto dto = KtsFollowsDto.builder().uuid(uuid).toId(id).build();
        return result(() -> {
            ktsFollowsService.deleteKtsFollows(dto);
            return BaseResponse.success();
        });

    }

    /**
     * 判断当前用户是否关注了某用户
     *
     * @param id 被关注人id
     * @return success or error
     */
    @GetMapping("isFollowing/v1/{id}")
    public BaseResponse<Boolean> isFollowing(@RequestHeader("userDataUuid") Integer uuid,
                                             @PathVariable("id") Integer id) {
        log.info("is following user, uuid = {}, id = {}", uuid, id);
        KtsFollowsDto dto = KtsFollowsDto.builder().uuid(uuid).toId(id).build();
        return result(() -> BaseResponse.success(ktsFollowsService.isFollowing(dto)));

    }

    /**
     * h5-获取指定用户的粉丝列表
     *
     * @param uuid 当前登陆人id
     * @param toId 被关注人id
     * @return PageInfo
     */
    @GetMapping("{toId}/followers")
    public BaseResponse<PageInfo<KtsFollowsH5Vo>> getFollowers(@RequestHeader("userDataUuid") Integer uuid,
                                                               @PathVariable("toId") Integer toId,
                                                               @RequestParam Integer pageNum,
                                                               @RequestParam Integer pageSize) {
        log.info("get followers, uuid = {}, toId = {}", uuid, toId);
        KtsFollowsDto dto = KtsFollowsDto.builder().uuid(uuid).toId(toId).pageNum(pageNum).pageSize(pageSize).build();
        return result(() -> BaseResponse.success(ktsFollowsService.getFollowers(dto)));
    }

    /**
     * h5-获取指定用户关注的人的列表
     *
     * @param uuid 用户id
     * @return PageInfo
     */
    @GetMapping("{uuid}/followings")
    public BaseResponse<PageInfo<KtsFollowsH5Vo>> getFollowing(@PathVariable("uuid") Integer uuid,
                                                               @RequestParam Integer pageNum,
                                                               @RequestParam Integer pageSize) {
        log.info("get followings, uuid = {}", uuid);
        KtsFollowsDto dto = KtsFollowsDto.builder().uuid(uuid).pageNum(pageNum).pageSize(pageSize).build();
        return result(() -> BaseResponse.success(ktsFollowsService.getFollowing(dto)));

    }

    /**
     * h5-获取某个用户关注的人的列表
     *
     * @param uuid 用户id
     * @return PageInfo
     */
    @GetMapping("/followings")
    public BaseResponse<PageInfo<KtsFollowsH5Vo>> getCurrentFollowing(@RequestHeader("userDataUuid") Integer uuid,
                                                               @RequestParam Integer pageNum,
                                                               @RequestParam Integer pageSize) {
        log.info("get followings, uuid = {}", uuid);
        KtsFollowsDto dto = KtsFollowsDto.builder().uuid(uuid).pageNum(pageNum).pageSize(pageSize).build();
        return result(() -> BaseResponse.success(ktsFollowsService.getFollowing(dto)));

    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
