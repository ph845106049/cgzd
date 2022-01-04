package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.AppFeedbackDto;
import com.cgzd.common.account.dto.AppFeedbackSearchDto;
import com.cgzd.common.account.vo.AppFeedbackInfoVo;
import com.cgzd.common.account.vo.AppFeedbackSearchVo;
import com.cgzd.common.account.vo.AppFeedbackTypeVo;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AppFeedBackService;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.function.Supplier;

/**
 * @Classname AppFeedBackController
 * @Author hongyu.guo
 * @Description 意见反馈相关接口
 * @Date 2021/12/15 15:26
 */
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class AppFeedbackController {

    private final AppFeedBackService feedbackService;

    /**
     * @Description 新增意见反馈接口
     * @param: feedbackDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse
     * @Author: hongyu.guo
     * @Date: 2021/12/15 16:19
     */
    @PostMapping("/save")
    public BaseResponse insertAppFeedback(@RequestBody @Validated AppFeedbackDto feedbackDto) {
        return result(() -> {
            feedbackService.insertAppFeedback(feedbackDto);
            return BaseResponse.success();
        });
    }

    /**
     * 获取feedback类型列表
     *
     * @return
     */
    @GetMapping("/getAppFeedbackType")
    public List<AppFeedbackTypeVo> getAppFeedbackType() {
        Long userId = RequestInfoUtil.getUserId();
        if (userId == null) {
            log.info("当前userId = [{}]为空", userId);
        }

        return feedbackService.getFeedbackTypes(userId);
    }

    /**
     * 获取feedback详情
     *
     * @return
     */
    @GetMapping("/getAppFeedbackDetail")
    public BaseResponse<AppFeedbackInfoVo> getAppFeedbackDetail(Long feedbackId) {
        Long userId = RequestInfoUtil.getUserId();
        if (userId == null) {
            log.info("当前userId = [{}]为空", userId);
        }

        AppFeedbackInfoVo detail = feedbackService.getFeedbackDetail(feedbackId);
        if (detail == null) {
            return BaseResponse.successMsg("没有查询到详情");
        }
        return BaseResponse.success(detail);
    }

    /**
     * 查询feedback列表
     *
     * @return
     */
    @GetMapping("/searchAppFeedback")
    public BaseResponse<PageInfo<List<AppFeedbackSearchVo>>> searchAppFeedback(AppFeedbackSearchDto dto) {
        Long userId = RequestInfoUtil.getUserId();
        if (userId == null) {
            log.info("当前userId = [{}]为空", userId);
        }

        PageInfo<List<AppFeedbackSearchVo>> pageInfo = feedbackService.searchFeedbackList(dto);
        if (pageInfo == null || CollectionUtils.isEmpty(pageInfo.getList())) {
            return BaseResponse.successMsg("没有查询到反馈信息");
        }
        return BaseResponse.success(pageInfo);
    }

    public <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }
}
