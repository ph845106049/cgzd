package com.cgzd.domain.account.convert;

import com.cgzd.common.account.dto.AppFeedbackDto;
import com.cgzd.domain.account.entity.AppFeedback;
import org.mapstruct.Mapper;

/**
 * @Classname AppFeedBackConvert
 * @Author hongyu.guo
 * @Description 意见反馈类型转换接口
 * @Date 2021/12/15 16:41
 */
@Mapper(componentModel = "spring")
public interface AppFeedBackConvert {

    AppFeedback convertToEntity(AppFeedbackDto feedbackDto);
}
