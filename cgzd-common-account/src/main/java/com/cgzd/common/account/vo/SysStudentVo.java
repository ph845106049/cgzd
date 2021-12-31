package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Accessors(chain = true)
public class SysStudentVo {

    /**
     * 重写id  防止long类型前端精度丢失
     */
    private String id;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 潜客ID
     */
    private String customerId;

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
     * 手机号
     */
    private String hidePhone;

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
     * 证件类型：0：身份证 1：其他 2:护照
     */
    private Integer cardType ;
    /**
     * 证件号码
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
     * 积分余额
     */
    private Integer score;

    /**
     * 账号余额
     */
    private BigDecimal balance;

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
     * 首单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime firstOrderTime;

    /**
     * 创建人-ID
     */
    private String createUser;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 修改人-ID
     */
    private String updateUser;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /**
     * 课程顾问id
     */
    @LongToString
    private Long counselorId;

    /**
     * 课程顾问
     */
    private String courseConsultant;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 学员标签列表
     */
    private List<SysStudentTagItemVo> tags;

}
