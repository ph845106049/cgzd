package com.cgzd.common.account.vo.kts.user;

import com.cgzd.common.assess.pojo.vo.question.AppQuestionListVO;
import com.cgzd.knowledge.vo.kts.KtsArticlesH5FeignVo;
import com.cgzd.knowledge.vo.kts.KtsMeditationH5FeignVo;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 用户收藏itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Data
@Accessors(chain = true)
public class KtsCollectionsItemVo {
    private static final long serialVersionUID = 1L;

    /**
     * 收藏对象
     */
    private String targetType;

    /**
     * 对象ID
     */
    private Integer id;

    /**
     * 其他字段  当 type 为article 时 存 宝典ID
     */
    private Integer sourceId;

    /**
     * 文章字段
     */
    private KtsArticlesH5FeignVo articles;

    /**
     * 冥想字段
     */
    private KtsMeditationH5FeignVo meditation;

    /**
     * 问题字段
     */
    private AppQuestionListVO question;

}
