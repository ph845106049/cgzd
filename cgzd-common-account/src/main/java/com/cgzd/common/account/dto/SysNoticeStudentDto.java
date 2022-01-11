package com.cgzd.common.account.dto;

import lombok.Data;

import java.util.List;

/**
 * 发送通知-学员入参
 * */
@Data
public class SysNoticeStudentDto {

    private Integer pageNo;
    private Integer pageSize;
    private String phoneOrName;
    private List<String> readFlag;

}
