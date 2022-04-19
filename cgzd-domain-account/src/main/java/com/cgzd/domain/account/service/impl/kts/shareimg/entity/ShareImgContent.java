package com.cgzd.domain.account.service.impl.kts.shareimg.entity;

import lombok.Data;

import java.util.Map;

@Data
public class ShareImgContent {

    private Integer uuid;

    private String month;

    private String day;

    private String lunar;

    private String week;

    private String title;

    private Map<String, Object> otherData;

}
