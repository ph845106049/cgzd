package com.cgzd.common.account.vo.kts.user;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 关注itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
@Data
@Accessors(chain = true)
public class KtsFollowsItemVo {
    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 用户ID
    */
    private Integer uuid;

    /**
    * 被关注人ID
    */
    private Integer toId;

    /**
    * 创建时间
    */
    private LocalDateTime createdAt;

    /**
    * 修改时间
    */
    private LocalDateTime updatedAt;

}
