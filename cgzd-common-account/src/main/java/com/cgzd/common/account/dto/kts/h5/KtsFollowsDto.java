package com.cgzd.common.account.dto.kts.h5;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * <p>
 * 关注Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class KtsFollowsDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID(后台赋值)
    */
    private Integer uuid;

    /**
    * 被关注人ID
    */
    @NotNull(message = "被关注人不能为空")
    private Integer toId;

    private Integer pageNum;

    private Integer pageSize;

}
