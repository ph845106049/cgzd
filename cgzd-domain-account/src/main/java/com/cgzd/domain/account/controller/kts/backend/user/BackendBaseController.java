package com.cgzd.domain.account.controller.kts.backend.user;

import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author wangnan
 * @create 2022/3/19
 */
public class BackendBaseController {
    @Resource
    protected KtsBackendDataBorderForRoleComponent backendDataBorderForRoleComponent;

    public static final String USER_ID = "userId";
    public static final String USER_SOURCE = "x-app-source";
    public static final String USER_NAME = "username";
    public static final String USER_DATA_UUID = "userDataUuid";
    public static final String BACKEND_OFFICE_TREE_PATH = "officeTreePath";

    protected String getHeader(String key) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        return null != request ? request.getHeader(key) : null;
    }

    protected Integer getUserIdForHeader() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String header = request.getHeader(USER_ID);
        int uuid = NumberUtils.toInt(header);
        return uuid;
    }

    protected Integer getUserDataUuid() {
        String userDataUuidValue = getHeader(USER_DATA_UUID);
        Integer userDataUuid = null;
        if (StringUtils.isBlank(userDataUuidValue)) {
            userDataUuid = NumberUtils.toInt(userDataUuidValue, -1);
        }
        return userDataUuid;
    }

    protected String getUserName() {
        String userName = getHeader(USER_NAME);
        return userName;
    }

    protected String getOfficeTreePath() {
        String officeTreePath = getHeader(BACKEND_OFFICE_TREE_PATH);
        return officeTreePath;
    }

    protected LoginInfoDto getLoginInfo() {
        String userName = getUserName();
        Integer userId = getUserIdForHeader();
        Integer userDataUuid = getUserDataUuid();
        // 暂时先不用
        String officeTreePath = getOfficeTreePath();
        KtsBackendDataBorderForRoleComponent.DataBorderInfo dataBorderInfo = backendDataBorderForRoleComponent.getTreePathByUserRole(userId);
        KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum = dataBorderInfo.getDataBorderEnum();
        String treePathByUserRole = dataBorderInfo.getOfficeTreePath();
        LoginInfoDto infoDto = new LoginInfoDto(userId, userName, userDataUuid, treePathByUserRole, dataBorderEnum);
        return infoDto;
    }
}
