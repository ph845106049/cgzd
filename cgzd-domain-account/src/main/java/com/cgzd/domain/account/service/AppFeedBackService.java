package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppFeedbackDto;

/**
 * @Classname AppFeedBackService
 * @Author hongyu.guo
 * @Description 意见反馈相关接口
 * @Date 2021/12/15 15:36
 */
public interface AppFeedBackService {

    /**
     * 新增意见反馈接口
     * @param feedbackDto
     */
    void insertAppFeedback(AppFeedbackDto feedbackDto);
}
