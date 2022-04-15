package com.cgzd.common.account.vo.kts.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 关注itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
@Data
@Accessors(chain = true)
public class KtsFollowsH5Vo {
    private static final long serialVersionUID = 1L;

    /**
    * 用户ID
    */
    private Integer uuid;

    /**
     * 姓名
     */
    @JsonProperty("realname")
    private String realName;

    /**
     * 专业职称 多个|分割
     */
    private String title;

    /**
    * 是否心理老师 1:是 0:否
    */
    @JsonProperty("is_native")
    private Integer isNative;

    /**
    * 是否可用
    */
    @JsonProperty("is_avaiable")
    private Integer isAvailable;

    /**
    * 头像
    */
    private String avatar;

    /**
    * 关注时间
    */
    @JsonProperty("followed_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime followedAt;

    /**
     * 自己是否关注此人
     */
    private Boolean following;

    /**
     * 本人是否被关注
     */
    @JsonProperty("followed_me")
    private Boolean followedMe;

}
