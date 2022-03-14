package com.cgzd.common.account.dto.kts.backend.user.psyteacher;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 更新心理咨询师
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class PsyteacherUpdateParam extends PsyteacherAddParam {
    @NotNull(message = "uuid不能为空")
    private Integer uuid;
}
