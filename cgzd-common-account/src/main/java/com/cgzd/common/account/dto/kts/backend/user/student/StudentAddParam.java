package com.cgzd.common.account.dto.kts.backend.user.student;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class StudentAddParam {
    // 姓名
    @NotNull
    private String realName;
    //性别
    @NotNull
    private Integer  gender;
    //手机号
    private String phone;
    //身份证号
    @NotNull
    private  String idCar;
    //生日
    private Data birthday;
    //学号
    @NotNull
    private String  studentNo;

    private SchoolDto officeGradeClass;
    //所属区域  [110000,110100,110101]  北京市|市辖区|东城区
    private List<Integer>  regionCodes;
    // 头像
    private String avatar;
}
