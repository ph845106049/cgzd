package com.cgzd.common.account.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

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
    private Long id;

    // 项目id
    private Long projectId;

    // 项目名称
    private String projectName;

    // 评价内容
    private String commentContent;

    //审核结果
    private String auditFlag;

    //风险词
    private String commentRiskWord;

    // 评价用户ID
    private String userId;

    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

}
