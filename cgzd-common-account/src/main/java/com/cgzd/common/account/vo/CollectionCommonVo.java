package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Classname CollectionCommonVo
 * @Author hongyu.guo
 * @Description
 * @Date 2021/12/22 14:20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CollectionCommonVo {

    private List list;

    /**
     * 总记录数
     */
    private Integer totalCount;

}
