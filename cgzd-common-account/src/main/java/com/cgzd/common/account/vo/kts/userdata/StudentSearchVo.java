package com.cgzd.common.account.vo.kts.userdata;

import lombok.Data;

import java.util.Date;

/**
 * @author wangnan
 * @create 2022/2/10
 */
@Data
public class StudentSearchVo {
    private Integer uuid;
    // 真实姓名
    private String readName;
    //手机号
    private String phone;
    //身份证
    private String idCard;
    //学号
    private String studentNo;
    //所属区域
    private String regionTreeName;
    //学校
    private String schoolsName;
    //班级
    private String classesName;
    //年级
    private String gradesName;
    //备注
    private String  remark;
    //状态
    private Integer status;
    //创建时间
    private Date createTime;
}
