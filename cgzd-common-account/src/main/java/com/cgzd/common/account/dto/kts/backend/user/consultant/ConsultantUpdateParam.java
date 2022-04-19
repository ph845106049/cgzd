package com.cgzd.common.account.dto.kts.backend.user.consultant;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/**
 * 更新心理咨询师
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ConsultantUpdateParam extends ConsultantInfoParam {
    @NotNull(message = "uuid不能为空")
    private Integer uuid;
}
