package com.cgzd.domain.account.entity.kts.announce;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 
 * Description:
 * 
 *
 * @author 
 */
@Entity
@Table(name="kts_announce")
public class KtsAnnounceWithBLOBs extends KtsAnnounce {
    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="content")
    private String content;

    /**
     * 需要给指定ID的用户同步公告
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="job_data")
    private String jobData;

}