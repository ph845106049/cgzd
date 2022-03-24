package com.cgzd.common.account.dto.kts.backend.user.consultant;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 添加心理咨询师
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ConsultantAddParam extends ConsultantInfoParam {
    @NotNull(message = "后台登录密码不能为空")
    private String password;
    @Setter(value = AccessLevel.PRIVATE )
    private List<Integer> regionCodes;
}
