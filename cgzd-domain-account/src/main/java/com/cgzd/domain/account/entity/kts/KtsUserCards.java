package com.cgzd.domain.account.entity.kts;

import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 
 *
 * @author 
 */
@Data
@Entity
@Table(name="kts_user_cards")
public class KtsUserCards   implements IEntityCreateUpdateDate{
    /**
     * 业务用户ID
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="uuid")
    @Id
    private Integer uuid;
    /**
     * 排序 数字越大约靠前
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="sort")
    private Integer sort;

    /**
     * 机构ID
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="org_id")
    private Integer orgId;

    /**
     * 机构名称 冗余
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="org_name")
    private String orgName;

    /**
     * 个性签名
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="signature")
    private String signature;

    /**
     * 咨询寄语
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="message")
    private String message;

    /**
     * 联系方式
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="contact")
    private String contact;

    /**
     * 个人简介
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="summary")
    private String summary;

    /**
     * 专业技能 多个|分割
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="skills")
    private String skills;

    /**
     * 技能标签中文
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="skill_labels")
    private String skillLabels;

    /**
     * 专业职称 多个|分割
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="professional_title")
    private String professionalTitle;

    /**
     * 自定义职称 多个|分割
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="custom_professional_title")
    private String customProfessionalTitle;

    /**
     * 资质图片
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="`natural`")
    private String natural;

    /**
     * 教育背景
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="education")
    private String education;

    /**
     * 督导时长
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="supervise_duration")
    private String superviseDuration;

    /**
     * 名片完成百分比
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="complete_rate")
    private Integer completeRate;

    /**
     * 查看次数
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="view_num")
    private Integer viewNum;

    /**
     * 是否开启预约 y 开启 n 不开启 默认不开启
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="appointment_status")
    private String appointmentStatus;

    /**
     * 预约完成次数
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="appointment_num")
    private Integer appointmentNum;

    /**
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

    /**
     * 受训背景
     *
     *
     * @mbg.generated Mon Mar 14 16:56:51 CST 2022
     */
    @Column(name="train")
    private String train;

    @Override
    public void setCreateTime(Date createTime) {
        this.createdAt=createTime;
    }

    @Override
    public Date getCreateTime() {
        return createdAt;
    }

    @Override
    public void setUpdateTime(Date updateTime) {
        this.updatedAt=updateTime;
    }

    @Override
    public Date getUpdateTime() {
        return updatedAt;
    }

}