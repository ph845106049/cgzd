package com.cgzd.common.account.enums.SysProjectComment;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname AuditFlagEnum
 * @Author zzj
 * @Description 评价审核状态
 * @Date 2021/12/30 11:34
 */
@AllArgsConstructor
@Getter
public enum AuditFlagEnum {

    AUDIT_FLAG_NOT(1,"未审核"),
    AUDIT_FLAG_ACCEPT(2,"审核通过"),
    AUDIT_FLAG_REJECT(3,"审核拒绝"),
    ;

    private Integer flag;
    private String  desc;

    /**
     * 获取label
     * @param flag
     * @return
     */
    public static String getFlagLabel(Integer flag) {
        for(AuditFlagEnum _flag : values())
        {
            if(flag.equals(_flag.getFlag()))
            {
                return _flag.getDesc();
            }
        }

        return null;
    }
}
