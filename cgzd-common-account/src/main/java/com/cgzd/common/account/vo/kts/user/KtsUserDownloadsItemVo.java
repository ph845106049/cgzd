package com.cgzd.common.account.vo.kts.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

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
public class KtsUserDownloadsItemVo {
    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 附件id
    */
    @JsonProperty("media_id")
    private Integer mediaId;

    /**
    * 附件名字
    */
    @JsonProperty("media_title")
    private String mediaTitle;

    /**
    * 下载地址
    */
    @JsonProperty("media_url")
    private String mediaUrl;

    /**
    * 附件后缀
    */
    @JsonProperty("media_type")
    private String mediaType;

    /**
     * 文件对应图标
     */
    @JsonProperty("mime_type_img")
    private String mimeTypeImg;

    /**
    * 所属对象类型
    */
    @JsonProperty("target_type")
    private String targetType;

    /**
    * 所属对象ID
    */
    @JsonProperty("target_id")
    private Integer targetId;

    /**
     * 是否删除
     */
    @JsonProperty("is_del")
    private Boolean isDel = false;

}
