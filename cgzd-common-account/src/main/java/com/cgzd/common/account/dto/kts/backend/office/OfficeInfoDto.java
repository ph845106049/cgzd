package com.cgzd.common.account.dto.kts.backend.office;

import lombok.Data;

/**
 * @author wangnan
 * @create 2022/2/11
 */
@Data
public class OfficeInfoDto {
    private Integer officeId;
    private String name ;
    private  String treePath;
    private Integer pid;

}
