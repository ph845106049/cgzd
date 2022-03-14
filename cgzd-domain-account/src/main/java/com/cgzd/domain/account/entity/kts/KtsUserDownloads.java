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
 * 用户下载实体类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KtsUserDownloads implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 用户ID
    */
    private Integer uuid;

    /**
    * 附件id
    */
    private Integer mediaId;

    /**
    * 附件名字
    */
    private String mediaTitle;

    /**
    * 下载地址
    */
    private String mediaUrl;

    /**
    * 附件后缀
    */
    private String mediaType;

    /**
    * 所属对象类型
    */
    private String targetType;

    /**
    * 所属对象ID
    */
    private Integer targetId;

    /**
    * 创建时间
    */
    private LocalDateTime createdAt;

    /**
    * 最近一次修改时间
    */
    private LocalDateTime updatedAt;

}
