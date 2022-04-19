package com.cgzd.common.account.vo.kts.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * <p>
 * itemVO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
@Data
@Accessors(chain = true)
public class KtsUserMeditationRecordsSumVo {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Integer uuid;

    /**
     * 姓名
     */
    private String realName;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 总数量
     */
    private Integer num;

    /**
     * 总时长 单位:秒
     */
    private Integer longTime;
}
