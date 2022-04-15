package com.cgzd.domain.account.entity.kts.org;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * Description:
 *
 * @author
 */
@Data
@Entity
@Table(name = "kts_org_users")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KtsOrgUsers {
    /**
     * @mbg.generated Sat Mar 19 15:28:13 CST 2022
     */
    @Column(name = "id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * userData表ID
     *
     * @mbg.generated Sat Mar 19 15:28:13 CST 2022
     */
    @Column(name = "uuid")

    private Integer uuid;

    /**
     * user表ID
     *
     * @mbg.generated Sat Mar 19 15:28:13 CST 2022
     */
    @Column(name = "user_id")

    private Integer userId;

    /**
     * 机构ID
     *
     * @mbg.generated Sat Mar 19 15:28:13 CST 2022
     */
    @Column(name = "type_id")

    private Integer typeId;

    /**
     * @mbg.generated Sat Mar 19 15:28:13 CST 2022
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * @mbg.generated Sat Mar 19 15:28:13 CST 2022
     */
    @Column(name = "updated_at")
    private Date updatedAt;

    /**
     * 设置管理员类型：org school
     *
     * @mbg.generated Sat Mar 19 15:28:13 CST 2022
     */
    @Column(name = "type")

    private String type;

}