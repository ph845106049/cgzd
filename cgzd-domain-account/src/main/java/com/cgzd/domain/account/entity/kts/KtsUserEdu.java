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
 * 用户教育局，学校，年纪班级数据 与user_data一对一关系
 *
 * @author 
 */
@Entity
@Data
@Table(name="kts_user_edu")
public class KtsUserEdu {
    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="user_id")
    @NotEmpty
    private Integer userId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="uuid")
    @NotEmpty
    private Integer uuid;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="bureau_id")
    @NotEmpty
    private Integer bureauId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="school_id")
    @NotEmpty
    private Integer schoolId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="grade_id")
    @NotEmpty
    private Integer gradeId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="class_id")
    @NotEmpty
    private Integer classId;

    /**
     * 创建时间
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     * 最近一次修改时间
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

}