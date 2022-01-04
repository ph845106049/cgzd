package com.cgzd.common.account.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author zzj
 * @date 2021-12-30 10:14:35
 */
@Data
@NoArgsConstructor
public class AppProjectCommentDto implements Serializable {

	private static final long serialVersionUID = 5363147503205150330L;

	//项目id
	@NotBlank(message = "项目ID不能为空")
	@JsonProperty("project_id")
	private String projectId;

	//项目名称
	private String projectName;

	//评价内容
	@Size(max = 300, message = "评价内容不能超过300字")
	@JsonProperty("comment_content")
	private String commentContent;
	//评价标签ID
	@JsonProperty("comment_tag")
	private List<String> commentTag;

}
