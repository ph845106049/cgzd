package com.cgzd.common.account.dto.kts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户点击记录实体类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-18
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KtsHitRecordsMsg implements Serializable {

    /**
    * 业务用户ID
    */
    private Integer uuid;

    /**
     * 对象类型
     */
    private String targetType;

    /**
     * 对象id
     */
    private Long targetId;

    /**
    * 相关对象title
    */
    private String targetTitle;

    /**
    * 子对象类型
    */
    private String targetSubType;

    /**
    * 相关对象子ID 课程章节ID
    */
    private Integer targetSubId;

    /**
    * 相关对象发布时间
    */
    private LocalDateTime targetPublishedAt;

    /**
    * 相关对象发布用户ID
    */
    private Integer targetPublishedBy;

    /**
    * 浏览器agent
    */
    private String agent;

    /**
    * 访问ip
    */
    private String ip;

}
