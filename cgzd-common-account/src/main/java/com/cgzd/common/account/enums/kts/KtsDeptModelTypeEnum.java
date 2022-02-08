package com.cgzd.common.account.enums.kts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangnan
 * @create 2022/2/8
 */
@AllArgsConstructor
@Getter
public enum KtsDeptModelTypeEnum {

    APP_MODELS_USER_USERDATA("App\\Models\\User\\UserData");
    private final String name;


}
