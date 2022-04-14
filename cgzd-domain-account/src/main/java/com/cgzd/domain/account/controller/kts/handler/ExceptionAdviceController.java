package com.cgzd.domain.account.controller.kts.handler;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.exception.KtsRepeatException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/3/24
 */
@ControllerAdvice
@Slf4j
public class ExceptionAdviceController {
    @ExceptionHandler({ KtsRepeatException.class })
    @ResponseBody
    public BaseResponse handException(HttpServletRequest request , KtsRepeatException e) throws Exception {
         final String methodName = "KtsRepeatException异常拦截Controller";
        String message = e.getMessage();
        String extMsg = e.getExtMsg();
        String requestUrl = request.getRequestURL().toString();
        String method = request.getMethod();
        String errorMsg = format("[%s] [异常] [requestUrl:%s] [method:%s] [message:%s] [extMsg:%s]", methodName, requestUrl, method, message, extMsg);
        log.error(errorMsg, e);
        return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(),message);
    }

}
