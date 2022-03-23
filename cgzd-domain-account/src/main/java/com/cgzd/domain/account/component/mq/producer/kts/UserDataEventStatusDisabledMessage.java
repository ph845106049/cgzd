package com.cgzd.domain.account.component.mq.producer.kts;

import lombok.Data;

/**
 * @author wangnan
 * @create 2022/3/23
 */
@Data
public class UserDataEventStatusDisabledMessage {
    private Integer uuid;
    private  Integer userId;
    private String source;
    private Integer officeId;
    private String officeTreePath;

}
