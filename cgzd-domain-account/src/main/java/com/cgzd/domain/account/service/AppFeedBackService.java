package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppFeedbackDto;
import com.cgzd.common.account.dto.AppFeedbackSearchDto;
import com.cgzd.common.account.vo.AppFeedbackInfoVo;
import com.cgzd.common.account.vo.AppFeedbackSearchVo;
import com.cgzd.common.account.vo.AppFeedbackTypeVo;
import com.github.pagehelper.PageInfo;

import java.util.List;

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

    /**
     * 获取feedback类型
     * @param userId 用户id
     * @return
     */
    List<AppFeedbackTypeVo> getFeedbackTypes(Long userId);

    /**
     * 获取用户反馈详情
     * @param feedbackId
     * @return
     */
    AppFeedbackInfoVo getFeedbackDetail(Long feedbackId);

    /**
     * 查询用户反馈列表
     * @param dto
     * @return
     */
    PageInfo<List<AppFeedbackSearchVo>> searchFeedbackList(AppFeedbackSearchDto dto);
}
