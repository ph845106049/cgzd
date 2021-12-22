package com.cgzd.domain.account.mapper;

import com.cgzd.domain.account.entity.AppFeedback;
import org.apache.ibatis.annotations.Mapper;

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
}
