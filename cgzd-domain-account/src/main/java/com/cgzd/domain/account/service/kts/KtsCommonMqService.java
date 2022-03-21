package com.cgzd.domain.account.service.kts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public interface KtsCommonMqService {

    void sendSupportMsg(Msg msg);

    void sendSupportHitMsg(Integer id);

    void sendCollectMsg(Msg msg);

    /**
     * 发送收藏点击记录
     * @param id 收藏id
     */
    void sendCollectHitMsg(Integer id);

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class Msg {

        /**
         * 1.点赞 2.取消点赞
         */
        private Integer method;

        /**
         * 对象类型 article:文章 answer：问答 comment：评论
         */
        private String targetType;

        /**
         * 对象ID
         */
        private Integer targetId;

        /**
         * 宝典id（如果点赞的文章，传当前文章所在的宝典id）
         */
        private Integer sourceId;

    }


}
