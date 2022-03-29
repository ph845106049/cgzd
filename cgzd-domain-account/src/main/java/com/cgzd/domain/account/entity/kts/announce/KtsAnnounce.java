package com.cgzd.domain.account.entity.kts.announce;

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
@Table(name="kts_announce")
public class KtsAnnounce {
    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 学校ID
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="office_id")
    
    private Integer officeId;

    /**
     * 教育局路径
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="office_tree_path")
    
    private String officeTreePath;

    /**
     * 公告类型 activity 活动公告 news 新闻通知
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="type")
    
    private String type;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="title")
    private String title;

    /**
     * 公告位置 多个｜分割
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="local")
    
    private String local;

    /**
     * 是否需要报名 0 不需要 1 需要
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="is_apply")
    
    private Byte isApply;

    /**
     * 限制人数 0不限制 非0 为最多人数
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="apply_limit")
    
    private Integer applyLimit;

    /**
     * 报名人数
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="total_num")
    
    private Integer totalNum;

    /**
     * 活动开始时间
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="start_time")
    private Date startTime;

    /**
     * 活动截止时间
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="end_time")
    private Date endTime;

    /**
     * 活动封面
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="cover")
    private String cover;

    /**
     * 公告状态 draft 草稿 published 发布 trashed 
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="status")
    
    private String status;

    /**
     * 发布人
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="created_by")
    private Integer createdBy;

    /**
     * 浏览次数
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="hits")
    
    private Integer hits;

    /**
     * 联系电话
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="contact")
    
    private String contact;

    /**
     * 活动地址
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="address")
    
    private String address;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

    /**
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="deleted_at")
    private Date deletedAt;

    /**
     * 字典等级 默认0
     *
     *
     * @mbg.generated Mon Mar 28 21:38:51 CST 2022
     */
    @Column(name="is_sync")
    
    private Byte isSync;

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