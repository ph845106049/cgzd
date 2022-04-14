package com.cgzd.common.account.vo.kts.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
public class KtsUserMeditationRecordsItemVo {
    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 对象类型
    */
    @JsonProperty("target_type")
    private String targetType;

    /**
    * 对象ID
    */
    @JsonProperty("target_id")
    private Integer targetId;

    /**
    * 标题
    */
    private String title;

    /**
    * 封面图地址
    */
    private String cover;

    /**
    * 点击量
    */
    private Integer hits;

     /**
    * 时长 单位:秒
    */
    private Long duration;

     /**
     * 是否删除
     */
     @JsonProperty("is_delete")
    private Boolean idDelete = true;

    /**
    * 修改时间月日
    */
    @JsonProperty("date_time")
    @JsonFormat(pattern = "MM/dd", timezone = "GMT+8")
    private LocalDate dateTime;

    /**
    * 修改时间时分
    */
    @JsonProperty("hours_time")
    @JsonFormat(pattern = "HH:mm", timezone = "GMT+8")
    private LocalTime hoursTime;

}
