package com.cgzd.common.account.enums.kts;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TargetTypeEnum {

    ARTICLE("article", "文章"),
    ANSWER("answer", "问答"),
    COMMENT("comment", "评论"),
    QUESTION("question", "评论"),
    MEDITATION("meditation", "冥想"),
    ;

    private final String code;
    private final String name;

}
