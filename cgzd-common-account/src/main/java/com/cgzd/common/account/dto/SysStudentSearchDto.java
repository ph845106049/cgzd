package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.List;

@Data
@Accessors(chain = true)
public class SysStudentSearchDto {

    /**
     * 首单开始时间
     */
    private LocalDate firstOrderStartTime;

    /**
     * 首单结束时间
     */
    private LocalDate firstOrderEndTime;

    /**
     * 学员标签
     */
    private List<String> studentTagIds;

    /**
     * 姓名或者手机号
     */
    private String nameOrPhone;

    /**
     * 页码
     */
    private Integer pageNum;

    /**
     * 每页条数
     */
    private Integer pageSize;
    /**
     *  用户idlist
     * */
    private List<Long> userList;
    /**
     * 登录人id
     * */
    private Long loginUserId;

}
