package com.cgzd.common.account.vo.kts.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-17
 */
@Data
@Accessors(chain = true)
public class KtsUserClocksItemVo {
    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 用户ID
    */
    private Integer uuid;

    /**
    * 用户姓名
    */
    @JsonProperty("realname")
    private String realName;

    /**
    * 内容
    */
    private String content;

    /**
    * 创建时间
    */
    @JsonFormat(pattern = "MM/dd HH:mm", timezone = "GMT+8")
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

}
