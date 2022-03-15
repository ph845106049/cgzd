package com.cgzd.common.account.dto.kts.backend.user.psyteacher;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/**
 * 添加心理老师
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class PsyteacherAddParam extends PsyteacherInfoParam {
    @NotNull(message = "后台登录密码不能为空")
    private String password;

}
