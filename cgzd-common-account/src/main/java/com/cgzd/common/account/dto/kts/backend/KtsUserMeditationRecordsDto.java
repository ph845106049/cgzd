package com.cgzd.common.account.dto.kts.backend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class KtsUserMeditationRecordsDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID（后端赋值使用）
    */
    private Integer uuid;

    /**
     * 页数
     */
    private Integer pageNum;

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
    * 排序规则（后端赋值使用）
    */
    private String orderBy;

}
