package com.cgzd.common.account.vo.kts.user;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 用户点赞itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Data
@Accessors(chain = true)
public class KtsSupportsFeignItemVo {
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
    * 创建时间
    */
    private LocalDateTime createdAt;

    /**
    * 最近一次修改时间
    */
    private LocalDateTime updatedAt;

}
