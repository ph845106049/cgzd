package com.cgzd.common.account.vo.kts.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户下载itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Data
@Accessors(chain = true)
public class KtsDownloadBatchVo {
    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 附件id
    */
    private Integer mediaId;


    /**
    * 所属对象类型
    */
    private String targetType;

    /**
    * 所属对象ID
    */
    private Integer targetId;

    /**
     * 是否下载
     */
    private Boolean ifDownload;

}
