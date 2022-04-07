package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent.DataBorderEnum;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.util.BaseResponseUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author wangnan
 * @create 2022/3/19
 */
public class BackendBaseController {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Resource
    protected KtsBackendDataBorderForRoleComponent backendDataBorderForRoleComponent;
    @Resource
    protected KtsOfficeComponent ktsOfficeComponent;
    @Resource
    private KtsDeptComponent ktsDeptComponent;

    public static final String USER_ID = "userId";
    // public static final String USER_SOURCE = "x-app-source";
    public static final String USER_NAME = "username";
    public static final String USER_DATA_UUID = "userDataUuid";
    public static final String BACKEND_OFFICE_TREE_PATH = "officeTreePath";
    public static final String BACKEND_OFFICE_ID = "officeId";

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
        DataBorderEnum dataBorderEnum = dataBorderInfo.getDataBorderEnum();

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
        DataBorderEnum dataBorderEnum = loginInfo.getDataBorderEnum();
        if (DataBorderEnum.NONE.equals(dataBorderEnum)) {
            log.warn("[{}] [结束] [{}] [loginInfo:{}] [userId:{}] [userName:{}]", methodName,tipMsg, JSONUtil.toJsonStr(loginInfo), userId,userName);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), tipMsg);
        }

        if (!DataBorderEnum.ALL.equals(loginInfo.getDataBorderEnum())) {
            if (!loginInfo.isValid()) {
                String warnMsg = "当前用户没有授权数据权限";
                log.warn("[{}] [结束] [{}] [loginInfo:{}] [userId:{}] [userName:{}]", methodName,warnMsg,JSONUtil.toJsonStr(loginInfo),userId,userName);
                return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
            }
        }
        log.info("[{}] [完成] [有数据权限] [loginInfo:{}] [userId:{}] [userName:{}]", methodName,userId,JSONUtil.toJsonStr(loginInfo),userName);
        return BaseResponse.success();
    }
    protected BaseResponse<Boolean> isOfficeDataViewRangeWithin(LoginInfoDto loginInfoDto,
                                                                SchoolDto dto, String operationDesc ){
        return isOfficeDataViewRangeWithin(loginInfoDto, dto.getSchools(), dto.getGrades(), dto.getClasses(), operationDesc);
    }
    protected BaseResponse<Boolean> isOfficeDataViewRangeWithin(LoginInfoDto loginInfoDto,
                                                                Integer schoolId,Integer gradeId,
                                                                Integer classId,String operationDesc ){
         final String methodName = "判断学校的信息是否在可见范围内";
        DataBorderEnum dataBorderEnum = loginInfoDto.getDataBorderEnum();
        BaseResponse authoritResy = this.isDataAuthority(loginInfoDto, "");
        if (BaseResponseUtil.isError(authoritResy)) {
            return authoritResy;
        }

        OfficeInfoDto schoolInfoDto = ktsOfficeComponent.getOfficeInfoById(schoolId);
        if (Objects.isNull(schoolInfoDto)) {
            String warnMsg = "学校信息不正确";
            log.warn("[{}] [{}] [结束] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}]", methodName, operationDesc,warnMsg, schoolId, gradeId, classId, JSONUtil.toJsonStr(loginInfoDto));
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        String schoolTreePath = schoolInfoDto.getTreePath();
        String schoolName = schoolInfoDto.getName();
        //有数据范围
        if (DataBorderEnum.PATH_TREE == dataBorderEnum) {
            String officePathOfLoginInfo = loginInfoDto.getOfficeTreePath();
            //不在操作范围内
            if (!schoolTreePath.startsWith(officePathOfLoginInfo)) {
                String warnMsg = "当前学校不在可操作范围内";
                log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}]",
                        methodName, operationDesc,schoolName,warnMsg, schoolId, gradeId, classId, JSONUtil.toJsonStr(loginInfoDto));
                return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
            }
        }
        //忽略 none状态
        Map<Integer, String> queryIdMapOfGradeWithClass = new LinkedHashMap<>();
        if (gradeId != null) {
            queryIdMapOfGradeWithClass.put(gradeId,"年级");
        }
        if (classId != null) {
            queryIdMapOfGradeWithClass.put(classId,"班级");
        }
        List<DeptInfoDto> deptListOfGradeWithClass = ktsDeptComponent.getDeptInfoByIds(queryIdMapOfGradeWithClass.keySet());
        if (MapUtils.isNotEmpty(queryIdMapOfGradeWithClass) &&  CollectionUtils.isEmpty(deptListOfGradeWithClass)) {
            String warnMsg = "无效的年级和班级信息";
            log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}]",
                    methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId, JSONUtil.toJsonStr(loginInfoDto));
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }

        for (DeptInfoDto dept : deptListOfGradeWithClass) {
            Integer deptId = dept.getId();
            Integer pid = dept.getPid();
            Integer officeId = dept.getOfficeId();
            queryIdMapOfGradeWithClass.remove(deptId);
            //年级
            if (gradeId.equals(deptId)) {
                if (!schoolId.equals(officeId)) {
                    String warnMsg = "年级信息与学校信息不一致";
                    log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}]",
                            methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId, JSONUtil.toJsonStr(loginInfoDto));
                    return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
                }
                String gradeOfficeTreePth = dept.getOfficeTreePath();
                //进一步核实类型是否与业务数据类型一致
                if (!ktsDeptComponent.isGrade(dept)) {
                    String warnMsg = "年级信息与数据所属类型不一致";
                    log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [dept:{}]",
                            methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId,
                            JSONUtil.toJsonStr(loginInfoDto),
                            JSONUtil.toJsonStr(dept));
                    return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
                }
                if (!gradeOfficeTreePth.startsWith(schoolTreePath)) {
                    String warnMsg = "年级信息与学校信息匹配";
                    log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [dept:{}]",
                            methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId,
                            JSONUtil.toJsonStr(loginInfoDto),
                            JSONUtil.toJsonStr(dept));
                    return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
                }
            }
            //班级
            else if (classId.equals(dept.getId())) {
                if (!schoolId.equals(officeId)) {
                    String warnMsg = "班级信息与学校信息不一致";
                    log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [dept:{}]",
                            methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId,
                            JSONUtil.toJsonStr(loginInfoDto),
                            JSONUtil.toJsonStr(dept));
                    return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
                }
                        if(!gradeId.equals(pid)){
                            String warnMsg = "班级信息与年级信息不一致";
                            log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [dept:{}]",
                                    methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId,
                                    JSONUtil.toJsonStr(loginInfoDto),
                                    JSONUtil.toJsonStr(dept));
                            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
                        }
                String classOfficeTreePth = dept.getOfficeTreePath();
                //进一步核实类型是否与业务数据类型一致
                if (!ktsDeptComponent.isClass(dept)) {
                    String warnMsg = "班级信息与数据所属类型不一致";
                    log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [dept:{}]",
                            methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId,
                            JSONUtil.toJsonStr(loginInfoDto),
                            JSONUtil.toJsonStr(dept));
                    return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
                }
                if (!classOfficeTreePth.startsWith(schoolTreePath)) {
                    String warnMsg = "班级信息与学校信息匹配";
                    log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [dept:{}]",
                            methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId,
                            JSONUtil.toJsonStr(loginInfoDto),
                            JSONUtil.toJsonStr(dept));
                    return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
                }
            }else{
                String warnMsg = "未知的年级或班级信";
                log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [dept:{}]",
                        methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId,
                        JSONUtil.toJsonStr(loginInfoDto),
                        JSONUtil.toJsonStr(dept));
                return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
            }
        }
        //正常情况不会触发。异常情况兜底，结果集数据大于查询条件
        if (MapUtils.isNotEmpty(queryIdMapOfGradeWithClass)) {
            Collection<String> unknowns = queryIdMapOfGradeWithClass.values();
            String unknownMsg = StringUtils.join(unknowns, ",");
            String warnMsg =String.format( "未知的%s信息",unknownMsg);
            log.warn("[{}] [{}] [结束] [{}] [{}] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}]",
                    methodName, operationDesc, schoolName, warnMsg, schoolId, gradeId, classId, JSONUtil.toJsonStr(loginInfoDto));
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        log.warn("[{}] [{}] [完成] [通过] [schoolId:{}] [gradeId:{}] [classId:{}] [infoDto:{}] [deptList:{}]",
                methodName, operationDesc, schoolId, gradeId, classId,
                JSONUtil.toJsonStr(loginInfoDto),
                JSONUtil.toJsonStr(deptListOfGradeWithClass));
        return BaseResponse.success();
    }
}
