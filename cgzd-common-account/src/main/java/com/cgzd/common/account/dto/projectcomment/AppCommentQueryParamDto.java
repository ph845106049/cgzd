package com.cgzd.common.account.dto.projectcomment;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;

/**
 *
 * @author zzj
 * @date 2021-12-30 10:14:35
 */
@Data
@NoArgsConstructor
public class AppCommentQueryParamDto {
    private static final long serialVersionUID = 5363147503205110334L;

    //项目id
    @NotBlank(message = "项目ID不能为空")
    private String projectId;

    //页数
    private Integer pageNum;

    //每页大小
    private Integer pageSize;

}
