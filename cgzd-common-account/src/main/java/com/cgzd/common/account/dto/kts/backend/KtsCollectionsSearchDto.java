package com.cgzd.common.account.dto.kts.backend;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 用户收藏Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Data
@Accessors(chain = true)
public class KtsCollectionsSearchDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID（后台header获取赋值）
    */
    private Integer uuid;

    /**
    * 对象类型 article:文章 question：问答 quesmeditation：冥想
    */
    private String targetType;

    /**
    * 对象ID
    */
    private Integer targetId;

    /**
    * 宝典id（如果点赞的文章，传当前文章所在的宝典id）
    */
    private Integer sourceId;

    @NotNull(message = "当前页不能为空")
    private int pageNum;

    @NotNull(message = "每页条数不能为空")
    private int pageSize;

    /**
     * 排序（后台赋值）
     */
    private String orderBy;

}
