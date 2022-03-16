package com.cgzd.common.account.dto.kts.backend.user;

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
    private Date startDate;
    //结束时间
    private Date endDate;
    //培训机构
    private String  orgName;
    //培训名称
    private String  titleName;
}
