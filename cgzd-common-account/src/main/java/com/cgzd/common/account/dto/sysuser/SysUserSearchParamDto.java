package com.cgzd.common.account.dto.sysuser;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Collection;

/**
 * @author wangnan
 * @create 2022/2/14
 */
@Data
public class SysUserSearchParamDto {
    @NotNull(message = "userIds不能为空")
    @Size(min = 1,message = "userIds参数至少包含一个元素")
    private Collection<Long> userIds;

    /**
     * 考核通过标记状态  考核通过该标示 0-未通过;1-已通过
     */
    private Integer  passExaminationMark;

    private Integer pageNum=1;
    private Integer pageSize=15;
}
