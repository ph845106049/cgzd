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
public class AppProjectCommentVo {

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

    //评价标签
    @JsonProperty("comment_tag")
    private List<String> commentTag;

    //评价标签说明 追加字段
    @JsonProperty("comment_tag_label")
    private List<String> commentTagLabel;

    // 评价用户ID
    @LongToString
    @JsonProperty("user_id")
    private String userId;

    //评价用户名
    @JsonProperty("user_name")
    private String userName;

    //评价用户头像
    @JsonProperty("user_avatar")
    private String userAvatar;

    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @JsonProperty("create_time")
    private Date createTime;

    //是否已点赞
    @JsonProperty("is_up")
    private Boolean isUp;

    //点赞总数
    @JsonProperty("up_num")
    private Integer upNum;



}
