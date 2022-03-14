package com.cgzd.common.account.vo.kts.user;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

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
public class KtsCollectionsFeignItemVo {
    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 业务用户ID
    */
    private Integer uuid;

    /**
    * 收藏对象
    */
    private String targetType;

    /**
    * 收藏对象ID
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

    /**
    * 其他字段  当 type 为article 时 存 宝典ID
    */
    private Integer otherId;

}
