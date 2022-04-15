package com.cgzd.common.account.dto.kts.backend;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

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
public class KtsCollectionsFeignBatchDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID（后台header获取赋值）
    */
    private Integer uuid;

    /**
    * 对象类型 article:文章 question：问答 quesmeditation：冥想
    */
    @NotEmpty(message = "点赞对象不能为空")
    private String targetType;

    /**
    * 对象ID
    */
    @NotNull(message = "点赞对象id不能为空")
    private List<Integer> targetIds;

    /**
    * 宝典id（如果点赞的文章，传当前文章所在的宝典id）
    */
    private Integer sourceId;

}
