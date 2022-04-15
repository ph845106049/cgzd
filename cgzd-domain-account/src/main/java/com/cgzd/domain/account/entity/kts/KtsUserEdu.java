package com.cgzd.domain.account.entity.kts;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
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
public class KtsUserEdu implements IEntityCreateUpdateDate {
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
    
    private Integer userId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="uuid")
    
    private Integer uuid;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="bureau_id")
    
    private Integer bureauId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="school_id")
    
    private Integer schoolId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="grade_id")
    
    private Integer gradeId;

    /**
     *
     *
     * @mbg.generated Tue Feb 08 11:28:53 CST 2022
     */
    @Column(name="class_id")
    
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