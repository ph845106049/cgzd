package com.cgzd.common.account.dto;

import com.cgzd.common.account.vo.AppProjectCollectionVo;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Classname AppProjectCollectionDto
 * @Author hongyu.guo
 * @Description
 * @Date 2021/12/18 13:16
 */
@Data
@Accessors(chain = true)
public class AppProjectCollectionDto {

    private Long id;

    /**
     * 1:查询所有收藏状态(第一次进入列表)；2：只查询已收藏的；
     */
    private Integer flag;

    /**
     * 收藏状态（1：收藏；2：取消收藏）
     */
    @NotNull(message = "收藏状态不能为空")
    private Integer status;

    /**
     * 项目Id
     */
    @NotNull(message = "项目Id不能为空")
    private Long projectId;

    /**
     * 取消收藏个数
     */
    private Integer cancelCount;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 当前页
     */
    private Integer pageNum;

    /**
     * 分页单位
     */
    private Integer pageSize;

    /**
     * 收藏状态列表
     */
    private List<Integer> statusList;

}
