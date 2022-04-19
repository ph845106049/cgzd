package com.cgzd.common.account.vo.kts.userdata.feign;

import lombok.Data;

import java.util.Date;

/**
 * Created By MBG-GUI-EXTENSION https://github.com/spawpaw/mybatis-generator-gui-extension
 * Description:
 * 
 *
 * @author 
 */
@Data
public class UsersInfoVo {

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
     * 邮箱
     *
     *
     * @mbg.generated Wed Jan 19 11:08:03 CST 2022
     */
    
    private String email;

}