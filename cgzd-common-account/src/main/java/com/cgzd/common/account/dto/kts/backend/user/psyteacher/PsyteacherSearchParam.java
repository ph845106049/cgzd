package com.cgzd.common.account.dto.kts.backend.user.psyteacher;

import com.cgzd.common.account.dto.kts.backend.user.SearchBaseParam;
import lombok.Data;

import java.util.List;

/**
 * 心理老师管理搜索
 * @create 2022/3/2 18:06
 * @description
 */
@Data
public class PsyteacherSearchParam extends SearchBaseParam {
    //区域
    private List<Integer> regionList;
    //学校
    private Integer schools;
    //年级
    private Integer grades;
    //班级
    private  Integer  classes;
    //姓名
    private String realName;
    private String officeTreePath;
}