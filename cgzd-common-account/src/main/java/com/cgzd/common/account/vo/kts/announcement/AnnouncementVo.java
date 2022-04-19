package com.cgzd.common.account.vo.kts.announcement;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @author wangnan
 * @create 2022/3/29
 */
@Data
public class AnnouncementVo {
      private Integer id;
      private String title ;
      private String cover;
      private  String content;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date created_at;

}
