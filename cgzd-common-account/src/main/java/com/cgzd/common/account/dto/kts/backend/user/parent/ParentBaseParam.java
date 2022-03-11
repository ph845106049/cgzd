package com.cgzd.common.account.dto.kts.backend.user.parent;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 用户管理-家长管理
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ParentBaseParam {
    // 姓名
    @NotNull(message = "家长姓名不能为空")
    private String realName;
    
    //手机号
    @NotNull(message = "家长手机号不能为空")
    @Length(min = 11,max = 11,message = "家长手机号长度不正确")
    private String phone;

    //身份证号
    @NotNull(message = "家长身份证号不能为空")
    private  String idCard;

    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;
    // 所属区域
    @NotNull(message = "家长姓所属区域不能为空")
    @Size(min = 3,max = 3,message = "家长所属区域参数必须包含三级区域信息")
    private List<Integer>  regionCodes;
    // 头像
    private String avatar;




}
