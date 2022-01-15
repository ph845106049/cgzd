package com.cgzd.common.account.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @author : fht
 * @date : 2021/11/16 20:03
 * @description : 积分记录 - 列表查询DTO
 */
@Data
public class IntegralListQueryDTO implements Serializable {

    private static final long serialVersionUID = 8217662028567730723L;

    /**
     * 学员ID
     */
    @NotNull(message = "学员ID 不能为空！")
    private Long studentId;

    /**
     * 创建时间 - 开始时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeBegin;

    /**
     * 创建时间 - 结束时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;

}
