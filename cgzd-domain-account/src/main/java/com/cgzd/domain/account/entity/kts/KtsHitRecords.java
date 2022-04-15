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
public class KtsHitRecords implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 学校ID
    */
    private Integer officeId;

    /**
    * 教育局路径
    */
    private String officeTreePath;

    /**
    * 来源
    */
    private String source;

    /**
    * 业务用户ID
    */
    private Integer uuid;

    /**
    * 用户区域
    */
    private String userRegionName;

    /**
    * 用户区域全称
    */
    private String userRegionTreeName;

    /**
    * 用户区域码
    */
    private Integer userRegionCode;

    /**
    * 所有上级code码
    */
    private String userRegionTreePath;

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

    /**
    * 点击时间
    */
    private LocalDateTime createdAt;

}
