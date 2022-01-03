package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppFeedbackSearch {
    private Long userId;
    private String userName;
    private Integer feedfackType;
}
