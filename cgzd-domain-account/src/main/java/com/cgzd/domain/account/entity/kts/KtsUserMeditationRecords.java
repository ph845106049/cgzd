package com.cgzd.domain.account.entity.kts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KtsUserMeditationRecords implements Serializable {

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
