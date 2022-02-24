package com.cgzd.domain.account.mapper.primary;

import com.cgzd.domain.account.entity.AppFeedback;
import com.cgzd.domain.account.entity.AppFeedbackDetail;
import com.cgzd.domain.account.entity.AppFeedbackSearch;
import com.cgzd.domain.account.entity.AppFeedbackSearchResult;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname AppFeedBackMapper
 * @Author hongyu.guo
 * @Description 意见反馈相关接口
 * @Date 2021/12/15 16:31
 */
@Mapper
public interface AppFeedBackMapper {

    /**
     * 新增
     * @param appFeedback
     */
    void save(AppFeedback appFeedback);

    /**
     * 获取反馈详情，根据反馈id
     * @param feedbackId 反馈id
     * @return
     */
    AppFeedbackDetail getFeedbackDetailInfo(Long feedbackId);

    /**
     * 查询反馈信息
     * @param search
     * @return
     */
    List<AppFeedbackSearchResult> searchFeedbackInfo(AppFeedbackSearch search);
}
