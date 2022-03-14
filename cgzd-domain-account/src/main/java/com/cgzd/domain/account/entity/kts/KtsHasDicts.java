package com.cgzd.domain.account.entity.kts;

import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 
 *
 * @author 
 */
@Entity
@Table(name="kts_has_dicts")
@Data
public class KtsHasDicts  {
    /**
     * 字典ID
     *
     * @mbg.generated Mon Mar 14 16:54:32 CST 2022
     */
    @Column(name = "dict_id")
    private Integer dictId;

    /**
     * 模型名
     *
     * @mbg.generated Mon Mar 14 16:54:32 CST 2022
     */
    @Column(name = "model_type")
    private String modelType;
    /**
     * 模型ID
     *
     * @mbg.generated Mon Mar 14 16:54:32 CST 2022
     */
    @Column(name = "model_id")
    private Integer modelId;

}