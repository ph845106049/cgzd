package com.cgzd.domain.account.entity.kts;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Description:
 *
 * @author
 */
@Data
@Entity
@Table(name = "kts_user_emergency")
public class KtsUserEmergency {
    /**
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 业务用户ID
     *
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "uuid")

    private Integer uuid;

    /**
     * 姓名
     *
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "realname")

    private String realname;

    /**
     * 电话
     *
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "phone")

    private String phone;

    /**
     * 年龄
     *
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "age")

    private Byte age;

    /**
     * 地址
     *
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "address")

    private String address;

    /**
     * 备注
     *
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "note")

    private String note;

    /**
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "updated_at")
    private Date updatedAt;

    /**
     * 紧急联系信息
     *
     * @mbg.generated Mon Apr 11 14:47:14 CST 2022
     */
    @Column(name = "emergency_info")
    private String emergencyInfo;

}