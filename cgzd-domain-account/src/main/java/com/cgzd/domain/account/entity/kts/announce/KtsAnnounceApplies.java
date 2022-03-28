package com.cgzd.domain.account.entity.kts.announce;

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
 * 
 * Description:
 * 
 *
 * @author 
 */
@Entity
@Data
@Table(name="kts_announce_applies")
public class KtsAnnounceApplies  implements IEntityCreateUpdateDate {
    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 公告ID
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="announce_id")
    
    private Integer announceId;

    /**
     * 用户ID
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="uuid")
    
    private Integer uuid;

    /**
     * 真实姓名
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="realname")
    private String realname;

    /**
     * 昵称
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="nickname")
    private String nickname;

    /**
     * 手机号
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="phone_number")
    private String phoneNumber;

    /**
     * 创建时间
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     * 最近一次修改时间
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

    /**
     * notification 表ID
     *
     *
     * @mbg.generated Mon Mar 28 21:38:57 CST 2022
     */
    @Column(name="notif_id")
    
    private String notifId;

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