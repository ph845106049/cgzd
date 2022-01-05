package com.cgzd.domain.account.entity;

import com.cgzd.common.serializer.LongToString;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.cgzd.common.account.enums.SysProjectComment.AuditFlagEnum;
import org.springframework.boot.context.properties.bind.DefaultValue;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * 项目评价表
 *
 * @author zzj
 * @date 2021-12-30 11:14:35
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysProjectCommentEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	//主键ID
	@NotBlank(message = "主键ID不能为空")
	private String id;
	//评价用户ID
	@NotBlank(message = "评价用户ID不能为空")
	private String userId;
    //项目ID
	@NotBlank(message = "项目ID不能为空")
    private String projectId;
	//项目地址
	@NotBlank(message = "项目名称不能为空")
	private String projectName;
	//评价内容
	private String commentContent;
	//风险词 多个逗号分割
    private String commentRiskWord;
	//审核状态 1未审核 2 成功  3 失败 默认未审核
	private Integer auditFlag;

	//点赞总数
	private Integer upNum;
	//审核用户ID
    private String auditUser;
    //审核时间
	@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date auditTime;
	//是否删除 0:正常 1:删除 默认0
	private Boolean isDel;
	//创建用户ID
	private String createUser;
	//创建时间
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date createTime;
	//更新用户ID
	private String updateUser;
	//更新时间
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date updateTime;

}
