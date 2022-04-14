package com.cgzd.domain.account.entity.kts;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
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
@Data
@Table(name="kts_has_depts")
public class KtsHasDepts    {
    /**
     * 主键ID
     *
     *
     * @mbg.generated Tue Feb 08 11:28:33 CST 2022
     */
    @Column(name="dept_id")

    private Integer deptId;

    /**
     * 模型名
     *
     *
     * @mbg.generated Tue Feb 08 11:28:33 CST 2022
     */
    @Column(name="model_type")

    private String modelType;

    /**
     * 模型ID
     *
     *
     * @mbg.generated Tue Feb 08 11:28:33 CST 2022
     */
    @Column(name="model_id")

    private Long modelId;


}