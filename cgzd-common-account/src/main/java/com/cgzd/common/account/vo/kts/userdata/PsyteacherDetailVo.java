package com.cgzd.common.account.vo.kts.userdata;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantTrainingBackgroundDto;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherTrainingBackgroundDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 心理咨询师详情
 *
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class PsyteacherDetailVo {

    private Integer uuid;
    // 姓名
    private String realName;
    //性别
    private Integer gender;
    //手机号
    private String phone;
    //身份证号
    private String idCard;
    //生日
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;
    //区域
    private List<Integer> regionCodes;
    // 头像
    private String avatar;

    //后台登录名
    private String loginName;

    //学校班级年级
    private SchoolDto officeGradeClass;
    //专业职称 用户填写的内容
    private List<String> professionalTitles;

    //擅长领域
    private List<String > skillCodes;
    //咨询寄语
    private String message;
    // 个人简介
    private String summary;
    // 上传的资质图片URL地址
    private List<String> naturals;
    // 教育背景
    private String education = "";
    //受训背景
    private List<PsyteacherTrainingBackgroundDto> trainingBackgrounds;
}
