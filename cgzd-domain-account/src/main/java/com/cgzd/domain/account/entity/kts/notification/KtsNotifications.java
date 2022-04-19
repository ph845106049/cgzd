package com.cgzd.domain.account.entity.kts.notification;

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
 * 
 * Description:
 * 
 *
 * @author 
 */
@Entity
@Data
@Table(name="kts_notifications")
public class KtsNotifications {
    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="type")
    private String type;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="notifiable_type")
    
    private String notifiableType;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="notifiable_id")
    
    private Long notifiableId;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="read_at")
    private Date readAt;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:39:35 CST 2022
     */
    @Column(name="data")
    
    private String data;

}