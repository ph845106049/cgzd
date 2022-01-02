package com.cgzd.common.account.dto.projectcomment;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 评价审核提交数据
 * @author zzj
 * @date 2021-12-30 10:14:35
 */
@Data
@NoArgsConstructor
public class SysCommentAuditDto {
    private static final long serialVersionUID = 5363147503201110331L;

    //审核标记
    @NotNull(message = "审核状态不能为空")
    @JsonProperty("audit_flag")
    private Integer auditFlag;

    //审核ID数组
    private List<String> ids;

    //审核ID
    private String id;

    //审核操作用户ID
    private String auditUser;

    //审核时间
    private Date auditTime;

}
