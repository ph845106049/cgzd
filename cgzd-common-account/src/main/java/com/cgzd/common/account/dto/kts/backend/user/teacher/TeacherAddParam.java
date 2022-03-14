package com.cgzd.common.account.dto.kts.backend.user.teacher;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.util.kts.TeacherUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class TeacherAddParam extends  TeacherBaseParam{

    @NotNull(message = "未指定身份")
    private String identity;

    @AssertTrue(message = "无效的身份信息")
    public boolean isValidIdentity() {
        return TeacherUtil.isTeachersIdentity(identity);
    }
}
