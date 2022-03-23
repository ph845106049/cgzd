package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsOrgUserComponent;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author wangnan
 * @create 2022/3/19
 */
public class BackendBaseController {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Resource
    protected KtsBackendDataBorderForRoleComponent backendDataBorderForRoleComponent;

    public static final String USER_ID = "userId";
    public static final String USER_SOURCE = "x-app-source";
    public static final String USER_NAME = "username";
    public static final String USER_DATA_UUID = "userDataUuid";
    public static final String BACKEND_OFFICE_TREE_PATH = "officeTreePath";
    public static final String BACKEND_OFFICE_ID = "officId";

    protected String getHeader(String key) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        return null != request ? request.getHeader(key) : null;
    }

    protected Integer getUserIdByHeader() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String header = request.getHeader(USER_ID);
        int uuid = NumberUtils.toInt(header);
        return uuid;
    }

    protected Integer getUserDataUuidByHeader() {
        String userDataUuidValue = getHeader(USER_DATA_UUID);
        Integer userDataUuid = null;
        if (StringUtils.isBlank(userDataUuidValue)) {
            userDataUuid = NumberUtils.toInt(userDataUuidValue, -1);
        }
        return userDataUuid;
    }

    protected String getUserNameByHeader() {
        String userName = getHeader(USER_NAME);
        return userName;
    }

    protected String getOfficeTreePathByHeader() {
        String officeTreePath = getHeader(BACKEND_OFFICE_TREE_PATH);
        return officeTreePath;
    }
    protected Integer getOfficeIdByHeader() {
        String officeTreePathVal = getHeader(BACKEND_OFFICE_ID);
        int officeTreePath = NumberUtils.toInt(officeTreePathVal,-1);
        return officeTreePath;
    }

    protected LoginInfoDto getLoginInfo() {
         final String methodName = "getLoginInfo";
        String userName = getUserNameByHeader();
        Integer userId = getUserIdByHeader();
        Integer userDataUuid = getUserDataUuidByHeader();
        String officeTreePath = getOfficeTreePathByHeader();
        Integer officeId = getOfficeIdByHeader();

        KtsBackendDataBorderForRoleComponent.DataBorderInfo dataBorderInfo = backendDataBorderForRoleComponent.getTreePathByUserRole(userId);
        KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum = dataBorderInfo.getDataBorderEnum();
//        KtsOrgUserComponent.TreePathInfo treePathInfo = dataBorderInfo.getTreePathInfo();
//        String treePath = treePathInfo.getTreePath();
        if (StringUtils.isEmpty(officeTreePath)) {
            officeTreePath = "-1";
        }
        boolean valid = dataBorderInfo.isValid();
        LoginInfoDto infoDto = new LoginInfoDto(userId, userName, userDataUuid,officeId, officeTreePath,dataBorderEnum,valid);
           log.info("[{}] [infoDto:{}]", methodName, JSONUtil.toJsonStr(infoDto));
        return infoDto;
    }

    protected  BaseResponse  isDataAuthority(LoginInfoDto loginInfo,String tipMsg){
         final String methodName = "判断用户是否有数据权限";
        Integer userId = loginInfo.getUserId();
        String userName = loginInfo.getUserName();
        KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum = loginInfo.getDataBorderEnum();
        if (KtsBackendDataBorderForRoleComponent.DataBorderEnum.NONE.equals(dataBorderEnum)) {
            log.warn("[{}] [结束] [{}] [loginInfo:{}] [userId:{}] [userName:{}]", methodName,tipMsg, JSONUtil.toJsonStr(loginInfo), userId,userName);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), tipMsg);
        }

        if (!KtsBackendDataBorderForRoleComponent.DataBorderEnum.ALL.equals(loginInfo.getDataBorderEnum())) {
            if (!loginInfo.isValid()) {
                String warnMsg = "当前用户没有授权数据权限";
                log.warn("[{}] [结束] [{}] [loginInfo:{}] [userId:{}] [userName:{}]", methodName,warnMsg,JSONUtil.toJsonStr(loginInfo),userId,userName);
                return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
            }
        }
        log.info("[{}] [完成] [有数据权限] [loginInfo:{}] [userId:{}] [userName:{}]", methodName,userId,JSONUtil.toJsonStr(loginInfo),userName);
        return BaseResponse.success();
    }

}
