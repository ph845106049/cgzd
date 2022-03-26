package com.cgzd.domain.account.controller.interceptor;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/3/26
 */
@Component
@Slf4j
public class ControllerHandler implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
         final String methodName = "请求拦截器pre";
        Enumeration<String> headerNames = request.getHeaderNames();
        Map<String,String> headerInfo = new LinkedHashMap<>();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String header = request.getHeader(headerName);
            headerInfo.put(headerName,header);
        }
        StringBuffer requestURL = request.getRequestURL();
           log.info("[{}] [requestURL:{}] [headerNames:{}]", methodName,requestURL, JSONUtil.toJsonStr(headerInfo));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        final String methodName = "请求拦截器after";
        StringBuffer requestURL = request.getRequestURL();
        log.info("[{}] [requestURL:{}]", methodName,requestURL);
        if (ex != null) {
            String errorMsg = format("[%s] [异常] [requestURL:%s]", methodName,requestURL);
            log.error(errorMsg, ex);
        }
    }
}
