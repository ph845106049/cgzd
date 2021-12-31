package com.cgzd.common.account.enums.SysProjectComment;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname AuditFlagEnum
 * @Author zzj
 * @Description 评价标签
 * @Date 2021/12/30 11:34
 */
@AllArgsConstructor
@Getter
public enum CommentTagEnum {

    TAG_ID_1(1,"干货满满"),
    TAG_ID_2(2,"高性价比"),
    TAG_ID_3(3,"讲师专业"),
    TAG_ID_4(4,"深入浅出"),
    TAG_ID_5(5,"内容优质"),
    TAG_ID_6(6,"值了值了"),
    TAG_ID_7(7,"讲解清晰"),
    TAG_ID_8(8,"获益匪浅"),
    ;

    private Integer id;
    private String  name;
}
