package com.cgzd.domain.account.base;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * @author dlkang
 * @create 2022/3/3 14:32
 * @description
 */
public class BaseController {


    public static final String USER_ID = "userId";
    public static final String USER_SOURCE = "x-app-source";
    public static final String USER_NAME = "username";
    public static final String USRE_DATA_UUID = "userDataUuid";


    protected String getHeader(String key) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        return null != request ? request.getHeader(key) : null;
    }


}
