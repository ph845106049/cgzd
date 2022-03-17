package com.cgzd.common.account.vo.kts.user;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * VO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
@Data
@Accessors(chain = true)
public class KtsUserMeditationRecordsVo {
    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 用户ID
    */
    private Integer uuid;

    /**
    * 对象类型
    */
    private String targetType;

    /**
    * 对象ID
    */
    private Integer targetId;

    /**
    * 听的时间 单位秒
    */
    private Integer listenTime;

    /**
    * 创建时间
    */
    private LocalDateTime createdAt;

    /**
    * 最近一次修改时间
    */
    private LocalDateTime updatedAt;

}
