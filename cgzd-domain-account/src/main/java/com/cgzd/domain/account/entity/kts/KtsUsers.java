package com.cgzd.domain.account.entity.kts;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 
 *
 * @author 
 */
@Entity
@Table(name="kts_users")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KtsUsers implements IEntityCreateUpdateDate {
    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Integer id;

    /**
     * 用户名
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="username")
    private String username;

    /**
     * 昵称
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="nickname")
    
    private String nickname;

    /**
     * 后台头像
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="avatar")
    
    private String avatar;

    /**
     * 电话号码
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="phone")
    private String phone;

    /**
     * 身份证号
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="idcard")
    private String idcard;

    /**
     * 电话号码验证成功时间
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="phone_verified_at")
    private Date phoneVerifiedAt;

    /**
     * 邮箱
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="email")
    private String email;

    /**
     * 邮箱验证成功时间
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="email_verified_at")
    private Date emailVerifiedAt;

    /**
     * 密码
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="password")
    
    private String password;

    /**
     * 用户状态，0：账号被禁用，1：正常
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="status")
    
    private Boolean status;

    /**
     * 是否允许登录后台 1 允许 0 不允许
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="is_admin")
    
    private Boolean isAdmin;

    /**
     * 注册IP
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="created_ip")
    private String createdIp;

    /**
     * 创建用户ID
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="created_by")
    
    private Integer createdBy;

    /**
     * 最后登录时间
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="last_at")
    private Date lastAt;

    /**
     * 最后登录IP
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="last_ip")
    private String lastIp;

    /**
     * 上次API登录来源
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="last_api_source")
    
    private String lastApiSource;

    /**
     * 上次后台登录登录来源
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="last_admin_source")
    
    private String lastAdminSource;

    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="remember_token")
    private String rememberToken;

    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="deleted_at")
    private Date deletedAt;

    /**
     * office_id
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="office_id")
    private Integer officeId;

    /**
     * office_tree_path
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="office_tree_path")
    private String officeTreePath;

    /**
     * 菜单所属平台 1 系统 2 第三方平台 默认 1
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    @Column(name="platform")
    private Byte platform;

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