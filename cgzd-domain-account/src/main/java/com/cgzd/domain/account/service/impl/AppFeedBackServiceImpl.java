package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.dto.AppFeedbackDto;
import com.cgzd.common.account.enums.ProcessingEnum;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.convert.AppFeedBackConvert;
import com.cgzd.domain.account.mapper.AppFeedBackMapper;
import com.cgzd.domain.account.entity.AppFeedback;
import com.cgzd.domain.account.service.AppFeedBackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @Classname AppFeedBackServiceImpl
 * @Author hongyu.guo
 * @Description 意见反馈相关接口
 * @Date 2021/12/15 15:36
 */
@Service
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppFeedBackServiceImpl implements AppFeedBackService {

    private final AppFeedBackMapper feedBackMapper;

    private final AppFeedBackConvert feedBackConvert;

    /**
     * @Description 新增意见反馈接口
     * @param: feedbackDto
     * @return: void
     * @Author: hongyu.guo
     * @Date: 2021/12/15 16:29
     */
    @Override
    public void insertAppFeedback(AppFeedbackDto feedbackDto) {
        //Dto转Entity
        AppFeedback appFeedback = feedBackConvert.convertToEntity(feedbackDto);
        appFeedback.setUserId(RequestInfoUtil.getUserId()).setId(SnowflakeUtil.init(0L))
                .setCreateTime(LocalDateTime.now()).setUpdateTime(LocalDateTime.now())
                .setCreateUser(RequestInfoUtil.getUserId()).setUpdateUser(RequestInfoUtil.getUserId())
                .setProcessingResult(ProcessingEnum.NOT_DEAL_WITH.getCode());
        //新增
        feedBackMapper.save(appFeedback);
    }
}
