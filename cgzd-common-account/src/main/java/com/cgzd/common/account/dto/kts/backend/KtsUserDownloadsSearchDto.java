package com.cgzd.common.account.dto.kts.backend;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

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
public class KtsUserDownloadsSearchDto {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID(后台赋值)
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
     * 排序（后台赋值）
     */
    private String orderBy;


}
