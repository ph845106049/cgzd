package com.cgzd.common.account.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangnan
 * @create 2022/2/14
 */
@AllArgsConstructor
@Getter
public enum PassExaminationMarkEnum {
    NOT_PASSED_EXAMINATION_MARK_STATE(0,"考核未通过"),
    PASSED_EXAMINATION_MARK_STATE(1,"考核通过");
    private final Integer code;
    private final String name;
}
