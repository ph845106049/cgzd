package com.cgzd.common.account.dto.kts.backend.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 *  受训背景
 * @author wangnan
 * @create 2022/3/14
 */
@Data
public class TrainingBackgroundDo {

    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date start_at;
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date end_at;
    //培训机构
    private String  orgname;
    //培训名称
    private String  title;
}
