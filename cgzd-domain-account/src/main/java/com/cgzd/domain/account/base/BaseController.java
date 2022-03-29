package com.cgzd.domain.account.base;

import org.apache.commons.lang3.math.NumberUtils;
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
    public static final String USER_DATA_UUID = "userDataUuid";
    public static final String BACKEND_OFFICE_TRUE_PATH = "officeTreePath";

    protected String getHeader(String key) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        return null != request ? request.getHeader(key) : null;
    }

    protected Integer getHeaderForUserDataUUId() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String header = request.getHeader(USER_DATA_UUID);
        int uuid = NumberUtils.toInt(header);
        return uuid;
    }
    protected Integer getUserId(){
        Integer userId = NumberUtils.toInt(getHeader(BaseController.USER_ID));
        return userId;
    }
    protected String getUserSource(){

        String source = getHeader(BaseController.USER_SOURCE);
        return source;


    }
}
