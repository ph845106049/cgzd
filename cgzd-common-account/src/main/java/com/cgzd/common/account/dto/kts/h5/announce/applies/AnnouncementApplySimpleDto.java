package com.cgzd.common.account.dto.kts.h5.announce.applies;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * @author wangnan
 * @create 2022/3/29
 */
public class AnnouncementApplySimpleDto {
    //报名id
    private Integer id ;
    //通知id
    private String notifId;
    //活动id
    private Integer announceId;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date createdAt;
}

