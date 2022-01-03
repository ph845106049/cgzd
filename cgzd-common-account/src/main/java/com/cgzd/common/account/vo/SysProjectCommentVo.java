package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author zzj
 * @Version v1.0
 * @ClassName com.cgzd.common.account.vo.AppProjectCommentVo
 * @Date 2021/12/30 13:50
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@NoArgsConstructor
public class SysProjectCommentVo {

    private static final long serialVersionUID = 1L;

    // 项目评价id
    @LongToString
    private Long id;

    // 项目id
    @LongToString
    @JsonProperty("project_id")
    private Long projectId;

    // 项目名称
    @JsonProperty("project_name")
    private String projectName;

    // 评价内容
    @JsonProperty("comment_content")
    private String commentContent;

    //审核结果
    @JsonProperty("audit_flag")
    private Integer auditFlag;

    //扩展字段 审核说明
    @JsonProperty("audit_flag_label")
    private String auditFlagLabel;

    //风险词
    @JsonProperty("comment_risk_word")
    private String commentRiskWord;

    //风险词数组展示
    @JsonProperty("comment_risk_word_raw")
    private List<String> CommentRiskWordRaw;

    // 评价用户ID
    @JsonProperty("user_id")
    private String userId;

    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @JsonProperty("create_time")
    private Date createTime;

}
