package com.cgzd.domain.account.util;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BaseResponseUtil {

    public static   boolean isSuccess(BaseResponse<?> respons){
        return CodeConsEnum.SUCCESS_CODE.getCode().equals(respons.getCode());
    }
    public static   boolean isError(BaseResponse<?> respons){
        return !isSuccess(respons);
    }
}
