package com.cgzd.domain.account.entity.kts;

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
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 教育局，学校表
 *
 * @author 
 */
@Entity
@Data
@Table(name="kts_office")
public class KtsOffice {
    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 上级ID
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="pid")
    @NotEmpty
    private Integer pid;

    /**
     * 教育局名称
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="name")
    @NotEmpty
    private String name;

    /**
     * 英文名称
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="en_name")
    @NotEmpty
    private String enName;

    /**
     * 类型 bureau 教育局 school 学校
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="type")
    @NotEmpty
    private String type;

    /**
     * 状态 1 启用 0 禁用 默认 1 启用
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="status")
    @NotEmpty
    private Boolean status;

    /**
     * 上级路径
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="tree_path")
    @NotEmpty
    private String treePath;

    /**
     * 分级
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="level")
    @NotEmpty
    private Byte level;

    /**
     * 区域code
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="region_code")
    @NotEmpty
    private Integer regionCode;

    /**
     * 区域路径
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="region_tree_path")
    @NotEmpty
    private String regionTreePath;

    /**
     * 区域名称
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="region_tree_name")
    @NotEmpty
    private String regionTreeName;

    /**
     * 创建用户ID
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="created_by")
    @NotEmpty
    private Integer createdBy;

    /**
     * 创建时间
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     * 最近一次修改时间
     *
     *
     * @mbg.generated Tue Feb 08 11:28:15 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

}