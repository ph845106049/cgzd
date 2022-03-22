package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 
 *
 * @author 
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KtsUsersVO {
    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private Integer id;

    /**
     * 用户名
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String username;

    /**
     * 昵称
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String nickname;

    /**
     * 后台头像
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String avatar;

    /**
     * 电话号码
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */

    private String phone;

    /**
     * 身份证号
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String idcard;

    /**
     * 邮箱
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String email;

    /**
     * 密码
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String password;

    /**
     * 用户状态，0：账号被禁用，1：正常
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String status;

    /**
     * 是否允许登录后台 1 允许 0 不允许
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String isAdmin;

    /**
     * 注册IP
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String createdIp;

    /**
     * 创建用户ID
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private Integer createdBy;

    /**
     * 最后登录IP
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String lastIp;

    /**
     * 上次API登录来源
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String lastApiSource;

    /**
     * 上次后台登录登录来源
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String lastAdminSource;

    /**
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String rememberToken;

    /**
     * office_id
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private Integer officeId;

    /**
     * office_tree_path
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private String officeTreePath;

    /**
     * 菜单所属平台 1 系统 2 第三方平台 默认 1
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    private Byte platform;


    // 用户在kts_user_data表中的uuid字段
    private Integer userDataUuid;


    // kts_user_data表中的office_id
    private Integer officId;


}