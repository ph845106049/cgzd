package com.cgzd.common.account.vo.kts.announcement;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @author wangnan
 * @create 2022/3/29
 */
@Data
public class AnnouncementApplyVo {

    //报名id
    private Integer id ;
    private String notif_id;
    private AnnouncementVo announcement;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date created_at;
}
