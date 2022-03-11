package com.cgzd.common.account.dto.kts.backend.user.teacher;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Collection;

/**
 * @author wangnan
 * @create 2022/2/12
 */
@Data
public class TeacherExcelImportParam {
    // 姓名
    @NotNull(message = "姓名不能为空")
    private String realName;
    //性别
    @NotNull(message = "性别不能为空")
    private String gender;
    //手机号
    @NotNull(message = "手机号不能为空")
    private String phone;
    //身份证号
    @NotNull(message = "身份证号不能为空")
    private String idCard;
    //生日
    private String birthday;

    @Valid
    @NotNull(message = "所属学校/班级/年级信息不能为空")
    private SchoolDto officeGradeClass;
    @NotNull(message = "区域不能为空")
    private Collection<Integer> region;
}
