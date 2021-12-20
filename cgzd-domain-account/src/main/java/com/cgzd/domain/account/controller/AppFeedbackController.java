package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.AppFeedbackDto;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AppFeedBackService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    public <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier){
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }
}
