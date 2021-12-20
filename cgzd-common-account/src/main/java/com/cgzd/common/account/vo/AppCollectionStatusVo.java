package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Classname AppCollectionStatusVo
 * @Author hongyu.guo
 * @Description app练习题、项目收藏状态
 * @Date 2021/12/18 14:21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppCollectionStatusVo {

    /**
     * 收藏状态（1：收藏；2：取消收藏）
     */
    private Integer status;

}
