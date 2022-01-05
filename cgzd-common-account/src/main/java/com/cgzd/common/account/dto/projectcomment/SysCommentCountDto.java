package com.cgzd.common.account.dto.projectcomment;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class SysCommentCountDto {
    private static final long serialVersionUID = 5363147503201110331L;

    //审核状态
    private List<String> auditFlag;

    //评价ID
    private List<String> ids;

    //评价用户ID
    private String id;

    //是否删除
    private boolean isDel;

    //审核操作用户ID
    private String auditUser;

    //评价用户ID
    private String userId;

}
