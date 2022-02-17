package com.cgzd.common.account.dto.kts.backend.user.parent;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 用户管理-家长管理
 * 更新参数
 *
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class ParentUpdateParam extends ParentBaseParam {
    @NotNull(message = "家长uuid不能为空")
    private Integer uuid;

}
