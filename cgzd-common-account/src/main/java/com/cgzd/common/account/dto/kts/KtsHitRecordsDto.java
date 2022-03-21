package com.cgzd.common.account.dto.kts;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 用户点击记录Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-18
 */
@Data
@Accessors(chain = true)
public class KtsHitRecordsDto {
    private static final long serialVersionUID = 1L;

    private Integer id;

    private String targetType;

    private Long targetId;

    /**
    * 相关对象title
    */
    private String targetTitle;

    /**
    * 1
    */
    private String targetSubType;

    /**
    * 相关对象子ID 课程章节ID
    */
    private Integer targetSubId;



}
