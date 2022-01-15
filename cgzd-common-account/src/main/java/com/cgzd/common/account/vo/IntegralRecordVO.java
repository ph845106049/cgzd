package com.cgzd.common.account.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author : fht
 * @date : 2021/11/16 20:16
 * @description : 积分记录 - VO
 */
@Data
public class IntegralRecordVO implements Serializable {

    private static final long serialVersionUID = -2210181235451131334L;

    /**
     * ID
     */
    private String id;

    /**
     * 学员ID
     */
    private String studentId;

    /**
     * 事件类型 - 1:购买课程 2:课程学习
     */
    private Integer event;

    /**
     * 数量
     */
    private Integer amount;

    /**
     * 余额
     */
    private Integer balance;

    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
