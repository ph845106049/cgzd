package com.cgzd.common.account.dto.kts.backend.user.parent;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 用户管理-家长管理
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ParentAddParam extends  ParentBaseParam{

    @NotNull(message = "关系信息不能为空")
    private String relation;
    @Valid
    @NotNull(message = "关联学生信息不能为空")
    private ParentStudentInfo studentInfo;


}
