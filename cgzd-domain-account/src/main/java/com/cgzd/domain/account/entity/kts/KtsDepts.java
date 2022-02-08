package com.cgzd.domain.account.entity.kts;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.cgzd.common.market.pojo.entity.IEntityId;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 
 *
 * @author 
 */
@Entity
@Table(name="kts_depts")
@Data
public class KtsDepts implements IEntityId {

    /**
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 名称
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="name")
    private String name;

    /**
     * 班级别名
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="name_alias")
    private String nameAlias;

    /**
     * 分类 grade 年级 class 班级 dept 部门
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="type")
    private String type;

    /**
     * 上级ID
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="pid")
    private Long pid;

    /**
     * 路径
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="tree_path")
    private String treePath;

    /**
     * 路径全称
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="tree_name")
    private String treeName;

    /**
     * 学校教育局ID
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="office_id")
    private Long officeId;

    /**
     * 学校教育路径
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="office_tree_path")
    private String officeTreePath;

    /**
     * 创建时间
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     * 最近一次修改时间
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

    /**
     *
     *
     * @mbg.generated Tue Jan 18 19:13:03 CST 2022
     */
    @Column(name="deleted_at")
    private Date deletedAt;

}