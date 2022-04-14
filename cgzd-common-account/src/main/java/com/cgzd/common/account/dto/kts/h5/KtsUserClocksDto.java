package com.cgzd.common.account.dto.kts.h5;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * <p>
 * Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-17
 */
@Data
@Accessors(chain = true)
public class KtsUserClocksDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID（后台赋值）
    */
    private Integer uuid;

    /**
    * 对象类型
    */
    @NotEmpty(message = "对象类型不能为空")
    private String targetType;

    /**
    * 对象ID
    */
    @NotNull(message = "对象ID不能为空")
    private Integer targetId;

}
