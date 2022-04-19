package com.cgzd.common.account.dto.kts.feign.user;

import com.cgzd.common.account.dto.paging.PageBaseParam;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Collection;

/**
 * @author wangnan
 * @create 2022/3/29
 */
@Data
public class UserDataSearchParam extends PageBaseParam {

    private Collection<String> sourceRange;
    @NotNull(message = "officeTreePath不能为空")
    private String  officeTreePath;

}
