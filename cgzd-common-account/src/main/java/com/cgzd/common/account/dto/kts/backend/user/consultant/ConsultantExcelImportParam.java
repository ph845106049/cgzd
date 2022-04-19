package com.cgzd.common.account.dto.kts.backend.user.consultant;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 咨询师导入
 * @author wangnan
 * @create 2022/2/12
 */
@Data
public class ConsultantExcelImportParam {
    // 姓名
    @NotNull(message = "姓名不能为空")
    private String realName;
    //性别
    @NotNull(message = "性别不能为空")
    private String gender;
    //手机号
    @NotNull(message = "手机号不能为空")
    private String phone;
    //生日
    private String birthday;

    @Size(min = 3,max = 3,message = "区域信息层级不正确")
    private List<Integer> region;
    @NotNull(message = "机构不能为空")
    private  Integer orgId;

}
