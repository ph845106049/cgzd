package com.cgzd.common.account.dto.kts.h5;

import com.cgzd.common.account.dto.kts.backend.user.FillPersonalSchoolAboutName;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author dlkang
 * @create 2022/3/3 11:23
 * @description 我的信息接口返回值
 */
@Data
public class UserDetailResp implements FillPersonalSchoolAboutName {
    /**
     * 用户ID
     */
    private Integer uuid;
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
     * 年级班级信息
     */
    private String dept_name;
    /**
     * 班级为空
     */
    private String classesName="";
    /**
     * 年级为空
     */
    private String gradesName="";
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

    /**
     * 获得学校id
     *
     * @return
     */
    @Override
    public Integer getSchoolsId() {
        return office_id;
    }

    @Override
    public void setSchoolsName(String schoolsName) {
        //忽略
    }

    @Override
    public void setGradesName(String gradesName) {
        if (StringUtils.isNotEmpty(gradesName)) {
            this.gradesName = gradesName;
        }
    }

    @Override
    public void setClassesName(String classesName) {
        if (StringUtils.isNotEmpty(classesName)) {
            this.classesName=classesName;
        }
    }

    @Override
    public void setRemark(String remark) {
        //忽略
    }
}

