package com.cgzd.common.account.vo;

import com.cgzd.common.serializer.LongToString;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @Classname AppProjectCollectionVo
 * @Author hongyu.guo
 * @Description
 * @Date 2021/12/18 14:44
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppProjectCollectionVo {

    @LongToString
    private Long id;

    /**
     * 项目Id
     */
    @LongToString
    private Long projectId;

    /**
     * 收藏状态（1：收藏；2：取消收藏）
     */
    private Integer status;


    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目图片
     */
    private String projectImage;

    /**
     * 项目描述
     */
    private String describe;

    /**
     * 学习人数（已售基数）
     */
    private Long soldBase;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDateTime createTime;


}
