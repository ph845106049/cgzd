package com.cgzd.common.account.dto.kts.h5;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author dlkang
 * @create 2022/3/3 17:53
 * @description
 */
@Data
public class UserCardTrain {

    private String title;
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private String end_at;
    private String orgname;
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private String start_at;
}
