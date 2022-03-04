package com.cgzd.common.account.dto.kts.backend.user.teacher;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @author dlkang
 * @create 2022/3/2 18:12
 * @description 教师管理列表返回值
 */
@Data
public class TeacherSearchResp {

    private Long id;
    /**
     * 名称
     */
    private String realName;
    /**
     * 电话
     */
    private String phone;
    /**
     * 所属区域
     */
    private String regionTreeName;
    /**
     * 学校名称
     */
    private String schoolName;
    /**
     * 年级名称
     */
    private String gradeName;
    /**
     * 班级名称
     */
    private String className;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /**
     * 状态 0-账号被禁用 1-正常
     */
    private Integer status;
    /**
     * uuid
     */
    private String uuid;
}
