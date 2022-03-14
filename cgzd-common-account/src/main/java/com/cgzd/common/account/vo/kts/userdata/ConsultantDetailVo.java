package com.cgzd.common.account.vo.kts.userdata;

import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantTrainingBackgroundDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 心理咨询师详情
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ConsultantDetailVo {

    private  Integer uuid;
    // 姓名
    private String realName;
    //性别
    private Integer  gender;
    //手机号
    private String phone;
    //身份证号
    private  String idCard;
    //生日
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;
    //机构名称
    private String orgName;
    //擅长领域: 职场提升,亲子关系
    private List<String> skills;
    //所属区域  [110000,110100,110101]  北京市|市辖区|东城区
    private List<Integer>  regionCodes;
    // 头像
    private String avatar;
    //受训背景
    private  List<ConsultantTrainingBackgroundDto> tbackground;
}
