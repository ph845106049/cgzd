package com.cgzd.common.account.dto.kts.backend.user;

import cn.hutool.core.collection.CollectionUtil;
import com.cgzd.common.account.dto.paging.PageBaseParam;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

import javax.validation.constraints.Null;
import java.util.Collection;
import java.util.List;
import java.util.StringJoiner;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class SearchBaseParam extends PageBaseParam {
    private Collection<Integer> uuids;
    private  List<Integer>  regionList;
    private String keyword;
    //学校
    private Integer schools;
    //年级
    private Integer grades;
    //班级
    private  Integer  classes;
    @Null(message = "前端不能设置regionTreePath参数")
    @Setter(AccessLevel.PRIVATE)
    private String regionTreePath;
    @Null(message = "前端不能设置source参数")
    private String source;

    /**
     * 构建区域TreePath
     * @return
     */
    public String genRegionTreePath() {
        if (CollectionUtil.isNotEmpty(regionList)) {
            StringJoiner stringJoiner = new StringJoiner(",", ",", "");
            regionList.forEach(id -> {
                stringJoiner.add(String.valueOf(id));
            });
            regionTreePath = stringJoiner.toString();
            return regionTreePath;
        }
        return regionTreePath;
    }
}
