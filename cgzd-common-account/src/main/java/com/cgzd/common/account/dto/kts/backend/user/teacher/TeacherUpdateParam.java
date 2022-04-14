package com.cgzd.common.account.dto.kts.backend.user.teacher;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class TeacherUpdateParam extends TeacherBaseParam {
    @NotNull(message = "uuid不能为空")
    private Integer uuid;

}
