package com.cgzd.common.account.dto.kts.h5;

import lombok.Data;

import java.util.List;

/**
 * @author dlkang
 * @create 2022/3/4 14:23
 * @description
 */
@Data
public class UserDataEditReq {


    private String uuid;
    /**
     * 用户姓名
     */
    private String realname;
    /**
     * 性别
     */
    private Integer sex;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 区域code
     */
    private String region_code;
    private Integer regionCode;
    /**
     * 区域路径
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    private String regionTreePath;
    /**
     * 区域全称
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    private String regionTreeName;
    /**
     * 详细地址
     */
    private String address;
    /**
     * ===================名片Start
     * 个性签名
     */
    private String signature;
    /**
     * 咨询寄语
     */
    private String message;
    /**
     * 联系方式
     */
    private String contact;
    /**
     * 个人简介
     */
    private String summary;
    /**
     * 专业技能
     */
    private List<String> skills;
    /**
     * 专业技能
     */
    private String skillsStr;
    /**
     * 专业职称
     */
    private List<String> professional_title;
    /**
     * 专业职称
     */
    private String professionalTitleStr;
    /**
     * 自定义职称
     */
    private List<String> custom_professional_title;
    /**
     * 自定义职称
     */
    private String customProfessionalTitleStr;
    /**
     * 资质图片地址
     */
    private List<String> natural;
    /**
     * 资质图片地址
     */
    private String naturalStr;
    /**
     * 教育信息
     */
    private String education;
    /**
     * 培训信息
     */
    private List<UserCardTrain> train;
    /**
     * 培训信息
     */
    private String trainStr;
    /**
     * 督导时长Obj
     */
    private UserCardSuperviseDuration supervise_duration;
    /**
     * 督导时长Str
     */
    private String superviseDurationStr;
    /**
     * 头像
     */
    private String avatar;

    /**
     * 资料完成率
     */
    private Integer completeRate;
}
