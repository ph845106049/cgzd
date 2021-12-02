package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;

@Data
@Accessors(chain = true)
public class SysStudentDto {

    /**
     * 重写id  防止long类型前端精度丢失
     */
    private String id;
    /**
     * 学员姓名
     */
    private String fullName;

    /**
     * 学员昵称
     */
    private String nickName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 性别 - 1:男、2:女、3:未知
     */
    private Integer sex;

    /**
     * 微信号
     */
    private String weChat;

    /**
     * QQ号
     */
    private String qq;

    /**
     * 身份证号
     */
    private String cardId;

    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 省code
     */
    private String provinceCode;

    /**
     * 省name
     */
    private String provinceName;

    /**
     * 市code
     */
    private String cityCode;

    /**
     * 市name
     */
    private String cityName;

    /**
     * 县code
     */
    private String countyCode;

    /**
     * 县name
     */
    private String countyName;

    /**
     * 最高学历 - 1:大专以下、2:大专、3:本科、4:硕士、5:博士 默认 0
     */
    private Integer highestEducation;

    /**
     * 毕业院校
     */
    private String graduateSchool;

    /**
     * 学历类型 - 1:统招、2:成考、3:留学、4:自考、5:电大、6:党校、7:军校 默认 0
     */
    private Integer educationType;

    /**
     * 毕业时间
     */
    private LocalDate graduateTime;

    /**
     * 所学专业
     */
    private String major;

    /**
     * 渠道ID
     */
    private String channelId;

    /**
     * 联系方式1
     */
    private String phone1;

    /**
     * 联系方式2
     */
    private String phone2;

    /**
     * 联系方式3
     */
    private String phone3;

    /**
     * 紧急联系人1姓名
     */
    private String emergencyContactName1;

    /**
     * 紧急联系人1关系 - 1: 配偶 、2:子女、 3:朋友、 4:同事 、5:父亲、 6:母亲、 7:其他
     */
    private Integer emergencyContactRelation1;

    /**
     * 紧急联系人1联系方式
     */
    private String emergencyContactPhone1;

    /**
     * 紧急联系人2姓名
     */
    private String emergencyContactName2;

    /**
     * 紧急联系人2关系 - 1: 配偶 、2:子女、 3:朋友、 4:同事 、5:父亲、 6:母亲、 7:其他
     */
    private Integer emergencyContactRelation2;

    /**
     * 紧急联系人2联系方式
     */
    private String emergencyContactPhone2;

    /**
     * 备注
     */
    private String remark;

}
