package com.cgzd.common.account.vo.kts.userdata;

import lombok.Data;

/**
 * @author wangnan
 * @create 2022/2/9
 */
@Data
public class KtsUserDataBaseInfoVo {
    private Integer uuid;
    private Integer userId;
    // 昵称
    private String nickName ;
    // 真实姓名
    private String realName;
    // 头像地址
    private  String avatar ;
    //  学校ID  32
    private Integer officeId;
    // 教育局路径 ,27,32,
    private String officeTreePath;
}
