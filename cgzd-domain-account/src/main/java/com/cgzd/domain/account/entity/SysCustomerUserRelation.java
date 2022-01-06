package com.cgzd.domain.account.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 潜客用户关联表
 *
 * @author 
 */
public class SysCustomerUserRelation implements Serializable {
    /**
     * ID
     *
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    private Long id;

    /**
     * 潜客ID
     *
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    private Long customer_id;

    /**
     * 学习平台 - 用户ID
     *
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    private Long user_id;

    /**
     * 创建时间
     *
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    private Date create_time;

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    private static final long serialVersionUID = 1L;

    /**
     * This method returns the value of the database column cgzd_system..sys_customer_user_relation.id
     *
     * @return the value of cgzd_system..sys_customer_user_relation.id
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public Long getId() {
        return id;
    }

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public SysCustomerUserRelation withId(Long id) {
        this.setId(id);
        return this;
    }

    /**
     * This method sets the value of the database column cgzd_system..sys_customer_user_relation.id
     *
     * @param id the value for cgzd_system..sys_customer_user_relation.id
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * This method returns the value of the database column cgzd_system..sys_customer_user_relation.customer_id
     *
     * @return the value of cgzd_system..sys_customer_user_relation.customer_id
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public Long getCustomer_id() {
        return customer_id;
    }

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public SysCustomerUserRelation withCustomer_id(Long customer_id) {
        this.setCustomer_id(customer_id);
        return this;
    }

    /**
     * This method sets the value of the database column cgzd_system..sys_customer_user_relation.customer_id
     *
     * @param customer_id the value for cgzd_system..sys_customer_user_relation.customer_id
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public void setCustomer_id(Long customer_id) {
        this.customer_id = customer_id;
    }

    /**
     * This method returns the value of the database column cgzd_system..sys_customer_user_relation.user_id
     *
     * @return the value of cgzd_system..sys_customer_user_relation.user_id
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public Long getUser_id() {
        return user_id;
    }

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public SysCustomerUserRelation withUser_id(Long user_id) {
        this.setUser_id(user_id);
        return this;
    }

    /**
     * This method sets the value of the database column cgzd_system..sys_customer_user_relation.user_id
     *
     * @param user_id the value for cgzd_system..sys_customer_user_relation.user_id
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public void setUser_id(Long user_id) {
        this.user_id = user_id;
    }

    /**
     * This method returns the value of the database column cgzd_system..sys_customer_user_relation.create_time
     *
     * @return the value of cgzd_system..sys_customer_user_relation.create_time
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public Date getCreate_time() {
        return create_time;
    }

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public SysCustomerUserRelation withCreate_time(Date create_time) {
        this.setCreate_time(create_time);
        return this;
    }

    /**
     * This method sets the value of the database column cgzd_system..sys_customer_user_relation.create_time
     *
     * @param create_time the value for cgzd_system..sys_customer_user_relation.create_time
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    public void setCreate_time(Date create_time) {
        this.create_time = create_time;
    }

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", customer_id=").append(customer_id);
        sb.append(", user_id=").append(user_id);
        sb.append(", create_time=").append(create_time);
        sb.append("]");
        return sb.toString();
    }

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        SysCustomerUserRelation other = (SysCustomerUserRelation) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getCustomer_id() == null ? other.getCustomer_id() == null : this.getCustomer_id().equals(other.getCustomer_id()))
            && (this.getUser_id() == null ? other.getUser_id() == null : this.getUser_id().equals(other.getUser_id()))
            && (this.getCreate_time() == null ? other.getCreate_time() == null : this.getCreate_time().equals(other.getCreate_time()));
    }

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getCustomer_id() == null) ? 0 : getCustomer_id().hashCode());
        result = prime * result + ((getUser_id() == null) ? 0 : getUser_id().hashCode());
        result = prime * result + ((getCreate_time() == null) ? 0 : getCreate_time().hashCode());
        return result;
    }
}