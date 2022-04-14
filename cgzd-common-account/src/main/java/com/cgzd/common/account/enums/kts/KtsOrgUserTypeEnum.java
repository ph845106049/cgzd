package com.cgzd.common.account.enums.kts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangnan
 * @create 2022/3/19
 */
@AllArgsConstructor
@Getter
public enum KtsOrgUserTypeEnum {
    BUREAU("bureau", "教育局"),
    SCHOOL("school", "学校"),
    ORG("org", "机构");
    private String name;
    private String text;
}
