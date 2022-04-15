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
 * 关注实体类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KtsFollows implements Serializable {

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
