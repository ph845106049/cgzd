package com.cgzd.common.account.dto.kts.backend.dept;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/11
 */
@Data
public class DeptInfoDto {
    private Integer id;
    private String name ;
    private String type;
    private String nameAlias;
    private String officeTreePath;
    private Integer officeId;
    private Integer pid;
    private List<DeptInfoDto> childer=new ArrayList<>(10);
}
