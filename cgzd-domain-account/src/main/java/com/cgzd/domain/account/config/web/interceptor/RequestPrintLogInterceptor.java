package com.cgzd.domain.account.config.web.interceptor;

import cn.hutool.json.JSONUtil;
import com.cgzd.annotate.HttpRequestPrintLog;
import com.cgzd.domain.account.config.web.RequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.lang.String.format;

/**
 * @create 2022/3/26
 */
@Component
@Slf4j
public class RequestPrintLogInterceptor implements HandlerInterceptor {
    private HttpRequestPrintLog getMethod(Method currentMethod){
        HttpRequestPrintLog annotation = currentMethod.getAnnotation(HttpRequestPrintLog.class);
        if (annotation != null) {
            return annotation;
        }
        Class<?> declaringClass = currentMethod.getDeclaringClass();
        return declaringClass.getAnnotation(HttpRequestPrintLog.class);
    }
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        final String methodName = "请求拦截器pre";
        if (!(handler instanceof HandlerMethod)) {             
            return true;
        }
        Method currentMethod = ((HandlerMethod) handler).getMethod();
        HttpRequestPrintLog annotation = getMethod(currentMethod);
        if (annotation == null) {
            return true;
        }

        boolean printBodyJson = annotation.printBodyJson();
        boolean printHeader = annotation.printHeader();
        Enumeration<String> headerNames = request.getHeaderNames();
        Map<String, String> headerInfo = new LinkedHashMap<>();
        if (printHeader) {
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                String header = request.getHeader(headerName);
                headerInfo.put(headerName, header);
            }
        }

        StringBuffer requestURL = request.getRequestURL();
        String requestMethod = request.getMethod();
        String jsonParam = "";
        Map<String, String[]> parameterMap = request.getParameterMap();
        if (printBodyJson) {
            if (isJson(request)) {
                // 获取json字符串
                jsonParam = new RequestWrapper(request).getBodyString();
            }
        }


        log.info("[{}] [requestMethod:{}] [requestURL:{}] [headerNames:{}] [parameterMap:{}]  [bodyJson:{}]",
                methodName, requestMethod, requestURL, JSONUtil.toJsonStr(headerInfo), JSONUtil.toJsonStr(parameterMap), jsonParam);
        return true;
    }

    /**
     * 判断本次请求的数据类型是否为json
     *
     * @param request request
     * @return boolean
     */
    private boolean isJson(HttpServletRequest request) {
        if (request.getContentType() != null) {
            return request.getContentType().equals(MediaType.APPLICATION_JSON_VALUE) ||
                    request.getContentType().equals(MediaType.APPLICATION_JSON_UTF8_VALUE);
        }

        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        final String methodName = "请求拦截器after";
        StringBuffer requestURL = request.getRequestURL();
        log.info("[{}] [requestURL:{}]", methodName, requestURL);
        if (ex != null) {
            String errorMsg = format("[%s] [异常] [requestURL:%s]", methodName, requestURL);
            log.error(errorMsg, ex);
        }
    }
}
