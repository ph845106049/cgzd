package com.cgzd.domain.account.entity.kts.org;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * Description:
 *
 * @author
 */
@Data
@Entity
@Table(name = "kts_orgs")
public class KtsOrgs {
    /**
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 机构名称
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "name")

    private String name;

    /**
     * 类型
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "type")

    private String type;

    /**
     * 区域
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "region_code")

    private Integer regionCode;

    /**
     * 区域路径
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "region_tree_path")

    private String regionTreePath;

    /**
     * 区域全称
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "region_tree_name")

    private String regionTreeName;

    /**
     * 状态 1 启用 0 禁用
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "status")

    private Boolean status;

    /**
     * 学校ID
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "office_id")

    private Integer officeId;

    /**
     * 教育局路径
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "office_tree_path")

    private String officeTreePath;

    /**
     * 创建用户ID
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "created_by")

    private Integer createdBy;

    /**
     * 联系方式
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "contact")

    private String contact;

    /**
     * 机构图片
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "img")

    private String img;

    /**
     * 创建时间
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 最近一次修改时间
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "updated_at")
    private Date updatedAt;

    /**
     * 机构简介
     *
     * @mbg.generated Sat Mar 19 15:28:20 CST 2022
     */
    @Column(name = "content")
    private String content;

}