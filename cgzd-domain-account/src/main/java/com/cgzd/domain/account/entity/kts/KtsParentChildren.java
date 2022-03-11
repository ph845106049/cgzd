package com.cgzd.domain.account.entity.kts;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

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
@Table(name="kts_parent_children")
public class KtsParentChildren  {
    /**
     *
     *
     * @mbg.generated Wed Feb 16 20:00:04 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     *
     *
     * @mbg.generated Wed Feb 16 20:00:04 CST 2022
     */
    @Column(name="parent_uuid")
    
    private Integer parentUuid;

    /**
     *
     *
     * @mbg.generated Wed Feb 16 20:00:04 CST 2022
     */
    @Column(name="children_uuid")
    
    private Integer childrenUuid;

    /**
     * 类型
     *
     *
     * @mbg.generated Wed Feb 16 20:00:04 CST 2022
     */
    @Column(name="type")
    
    private String type;


}