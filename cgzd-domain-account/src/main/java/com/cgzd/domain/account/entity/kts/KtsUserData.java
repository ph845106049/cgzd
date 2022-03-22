package com.cgzd.domain.account.entity.kts;

import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 
 *
 * @author 
 */
@Entity
@Table(name="kts_user_data")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KtsUserData implements IEntityCreateUpdateDate, KtsRegionComponent.FillRegionInfo, KtsOfficeComponent.FillOfficeInfo {
    /**
     * 业务用户主键
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="uuid")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uuid;

    /**
     * 登录用户ID
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="user_id")
    private Integer userId;

    /**
     * 用户角色数据
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="source")
    private String source;

    /**
     * 用户昵称
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="nickname")
    private String nickname;

    /**
     * 用户性别,值为1时是男性，值为2时是女性，值为0时是未知
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="sex")
    private Byte sex;

    /**
     * 实名
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="realname")
    private String realname;

    /**
     * 用户头像路径
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="avatar")
    private String avatar;

    /**
     * 年龄
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="age")
    private Byte age;

    /**
     * 生日
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="birthday")
    private Date birthday;

    /**
     * 区域
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="region_code")
    private Integer regionCode;

    /**
     * 区域路径
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="region_tree_path")
    private String regionTreePath;

    /**
     * 区域全称
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="region_tree_name")
    private String regionTreeName;

    /**
     * 身份证号
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="idcard")
    private String idcard;

    /**
     * 学号
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="student_no")
    private String studentNo;

    /**
     * 详细地址
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="address")
    private String address;

    /**
     * 工作单位
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="work")
    private String work;

    /**
     * 工作职称
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="position")
    private String position;

    /**
     * 学校ID
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="office_id")
    private Integer officeId;

    /**
     * 教育局路径
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="office_tree_path")
 
    private String officeTreePath;

    /**
     * 账号禁用状态，0：账号被禁用，1：正常
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="status")
 
    private Boolean status;

    /**
     * 用户数据状态，0：用户资料需要完善，1：正常
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="state")
 
    private Boolean state;

    /**
     * 创建时间
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="created_at")
    private Date createdAt;

    /**
     * 最近一次修改时间
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="updated_at")
    private Date updatedAt;

    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="deleted_at")
    private Date deletedAt;

    /**
     * 设置身份类型：teacher president
     *
     *
     * @mbg.generated Wed Jan 19 11:07:51 CST 2022
     */
    @Column(name="identity")
 
    private String identity;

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