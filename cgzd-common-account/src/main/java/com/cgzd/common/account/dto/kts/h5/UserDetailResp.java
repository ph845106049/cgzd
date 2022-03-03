package com.cgzd.common.account.dto.kts.h5;

import lombok.Data;

/**
 * @author dlkang
 * @create 2022/3/3 11:23
 * @description 我的信息接口返回值
 */
@Data
public class UserDetailResp {
    /**
     * 用户ID
     */
    private String uuid;
    /**
     * 详情地址
     */
    private String address;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 生日
     */
    private String birthday;
    /**
     * 是否包含名片
     */
    private Boolean has_card;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 学校id
     */
    private Integer office_id;
    /**
     * 学校名称
     */
    private String office_name;
    /**
     * 姓名
     */
    private String realname;
    /**
     * 区域code
     */
    private String region_code;
    /**
     * 区域名称
     */
    private String region_name;
    /**
     * 区域全称
     */
    private String region_tree_name;
    /**
     * 区域码数组
     */
    private String region_tree_path;
    /**
     * 性别0未知 1 男 2 女
     */
    private Integer sex;
    /**
     * 平台
     */
    private String source;
    /**
     * 信息是否完善 1 完善 0 未完善
     */
    private Integer state;
}

