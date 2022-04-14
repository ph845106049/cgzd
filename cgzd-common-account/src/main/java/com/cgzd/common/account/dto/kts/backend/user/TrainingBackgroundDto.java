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
public class TrainingBackgroundDto {
    //开始时间
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date startDate;
    //结束时间
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date endDate;
    //培训机构
    private String  orgName;
    //培训名称
    private String  titleName;
}
