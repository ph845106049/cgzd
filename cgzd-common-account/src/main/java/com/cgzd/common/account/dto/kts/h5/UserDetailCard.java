package com.cgzd.common.account.dto.kts.h5;

import lombok.Data;

import java.util.List;

/**
 * @author dlkang
 * @create 2022/3/3 16:42
 * @description
 */
@Data
public class UserDetailCard extends UserDetailResp {


    /**
     * 预约完成次数
     */
    private Integer appointment_num;
    /**
     * 是否开启预约	y-是 n-否
     */
    private String appointment_status;
    /**
     * 完成率
     */
    private Integer complete_rate;
    /**
     * 联系方式
     */
    private String contact;
    /**
     * 自定义职称
     */
    private String customProfessionalTitleStr;
    /**
     * 自定义职称
     */
    private List<String> custom_professional_title;
    /**
     * 教育信息
     */
    private String education;
    /**
     * 咨询寄语
     */
    private String message;
    /**
     * 资质图片地址
     */
    private String naturalStr;
    /**
     * 资质图片地址
     */
    private List<String> natural;
    /**
     * 机构ID
     */
    private Integer org_id;
    /**
     * 机构名称
     */
    private String org_name;
    /**
     * 专业职称
     */
    private String professionalTitleStr;
    /**
     * 专业职称
     */
    private List<String> professional_title;
    /**
     * 个性签名
     */
    private String signature;
    /**
     * 专业职称Str
     */
    private String skillLabelsStr;
    /**
     * 专业职称
     */
    private List<String> skill_labels;
    /**
     * 专业技能
     */
    private String skillsStr;
    /**
     * 专业技能
     */
    private List<String> skills;
    /**
     * 个人简介
     */
    private String summary;
    /**
     * 查看数
     */
    private Integer view_num;
    /**
     * 培训信息
     */
    private String trainStr;
    /**
     * 培训信息
     */
    private List<UserCardTrain> train;
    /**
     * 督导时长Str
     */
    private String superviseDurationStr;
    /**
     * 督导时长Obj
     */
    private UserCardSuperviseDuration supervise_duration;

}
