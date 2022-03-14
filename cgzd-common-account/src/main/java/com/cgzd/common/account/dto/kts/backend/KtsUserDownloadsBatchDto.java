package com.cgzd.common.account.dto.kts.backend;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 用户下载Dto类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Data
@Accessors(chain = true)
public class KtsUserDownloadsBatchDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID
    */
    @NotNull(message = "用户ID不能为空")
    private Integer uuid;

    /**
    * 附件id
    */
    @NotNull(message = "媒体文件id不能为空")
    private List<Integer> mediaIds;

    /**
    * 所属对象类型 TargetTypeEnum.java
    */
    @NotEmpty(message = "媒体文件所属对象类型不能为空")
    private String targetType;

    /**
    * 所属对象ID
    */
    @NotNull(message = "媒体文件所属对象id不能为空")
    private Integer targetId;

}
