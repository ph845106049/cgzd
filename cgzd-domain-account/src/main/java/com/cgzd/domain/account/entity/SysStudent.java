package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysStudent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 潜客ID
     */
    private Long customerId;

    /**
     * 学员姓名
     */
    private String fullName;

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
     * 最高学历 - 1:大专以下、2:大专、3:本科、4:硕士、5:博士
     */
    private Integer highestEducation;

    /**
     * 毕业院校
     */
    private String graduateSchool;

    /**
     * 学历类型 - 1:统招、2:成考、3:留学、4:自考、5:电大、6:党校、7:军校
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
    private Long channelId;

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
     * 积分余额
     */
    private Integer score;

    /**
     * 账号余额
     */
    private BigDecimal balance;

    /**
     * 课程顾问id
     */
    private Long counselorId;

    /**
     * 是否学员 1：是 0 否（普通用户）
     */
    private Boolean isActive;

    /**
     * 学员状态 1：在读学员 2：历史学员
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    private Boolean isDel;

    /**
     * 首单时间
     */
    private LocalDateTime firstOrderTime;

    /**
     * 创建人-ID
     */
    private Long createUser;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改人-ID
     */
    private Long updateUser;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 证件类型：0：身份证 1：其他 2:护照
     */
    private Integer cardType ;


    /**
     * 学习截止时间
     */
    private Date studyEndTime;

}
