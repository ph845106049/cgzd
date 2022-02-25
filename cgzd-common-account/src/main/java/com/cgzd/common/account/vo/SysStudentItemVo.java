package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class SysStudentItemVo {

    /**
     * 学员id
     */
    private String id;

    /**
     * 用户id
     */
    private String userId;

    /**
     * 学员姓名
     */
    private String fullName;

    /**
     * 学员昵称
     */
    private String nickName;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 性别 - 1:男、2:女、3:未知
     */
    private Integer sex;

    /**
     * 生日
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate birthday;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 项目数
     */
    private Integer projectCount;

    /**
     * 累计学习时长（分钟）
     */
    private Integer learningTime;

    /**
     * 学习总课次数
     */
    private Integer learnCount;

    /**
     * 学习已完成课次数
     */
    private Integer learnFinish;

    /**
     * 课程顾问id
     */
    @LongToString
    private Long counselorId;

    /**
     * 课程顾问名称
     */
    private String courseConsultant;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 首单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime firstOrderTime;

    /**
     * 最后登陆时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime loginDate;
}
