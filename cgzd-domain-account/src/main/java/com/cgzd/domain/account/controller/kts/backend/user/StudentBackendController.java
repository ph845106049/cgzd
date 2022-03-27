package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.cgzd.annotate.HttpRequestPrintLog;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.account.vo.kts.userdata.StudentSearchVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import com.cgzd.domain.account.component.kts.KtsOrgUserComponent;
import com.cgzd.domain.account.config.properties.ImportTemplateProperties;
import com.cgzd.domain.account.constants.HeaderParamName;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.exception.KtsRepeatException;
import com.cgzd.domain.account.service.kts.backend.user.BackendStudentService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.util.BaseResponseUtil;
import com.cgzd.domain.account.util.DateUtil;
import com.cgzd.domain.account.util.excel.ExportExcelUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import static java.lang.String.format;

/**
 * 用户管理->学生管理
 * @author wangnan
 * @create 2022/1/19
 */
@RestController
@RequestMapping("/account/kts/backend/user/student")
public class StudentBackendController  extends BackendBaseController {
    @Resource
    private BackendStudentService backendStudentService;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private ImportTemplateProperties importTemplateProperties;
    private final static  KtsSourceEnum STUDENT_SOURCE=KtsSourceEnum.STUDENT;
    @Resource
    private KtsOrgUserComponent ktsOrgUserComponent;
    private KtsBackendDataBorderForRoleComponent ktsBackendDataBorderPathForRoleComponent;
    //添加
    @HttpRequestPrintLog(printHeader = true)
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody @Valid StudentAddParam studentAddParam) {
         final String methodName = "添加学生请求";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有添加学生权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        BaseResponse<Boolean> viewRangeWithinRes = this.isOfficeDataViewRangeWithin(loginInfo, studentAddParam.getOfficeGradeClass(), methodName);
        if (BaseResponseUtil.isError(viewRangeWithinRes)) {
              log.warn("[{}] [结束] [viewRangeWithinRes:{}] [studentAddParam:{}]", methodName,JSONUtil.toJsonStr(viewRangeWithinRes),JSONUtil.toJsonStr(studentAddParam));
            return viewRangeWithinRes;
        }

        if (StringUtils.isEmpty(studentAddParam.getPhone())) {
            studentAddParam.setPhone(null);
        }

        BaseResponse<Boolean> baseResponse = backendStudentService.add(studentAddParam);
        return baseResponse;
    }

    //搜索
    @PostMapping("/search")
    public  BaseResponse<PageResult<StudentSearchVo>> query(@RequestBody @Valid StudentSearchParam studentSearchParam) {
     final String methodName = "学生列表查询";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有学生列表查询权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        String officeTreePath = loginInfo.getOfficeTreePath();
        KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum = loginInfo.getDataBorderEnum();
        studentSearchParam.setOfficeTreePath(null);
        if (KtsBackendDataBorderForRoleComponent.DataBorderEnum.PATH_TREE.equals(dataBorderEnum)) {
            studentSearchParam.setOfficeTreePath(officeTreePath);
            log.info("[{}] [指定查询数据范围] [officeTreePath:{}] [userId:{}] [userName:{}]",
                    methodName,officeTreePath,loginInfo.getUserId(),loginInfo.getUserName());
        }

        BaseResponse<PageResult<StudentSearchResultDto>> searchResult = backendStudentService.search(studentSearchParam);

        BaseResponse<PageResult<StudentSearchVo>> baseResponse = new BaseResponse();
        baseResponse.setCode(searchResult.getCode());
        baseResponse.setFriendlyMsg(searchResult.getFriendlyMsg());
        baseResponse.setMsg(searchResult.getMsg());
        PageResult<StudentSearchResultDto> data = searchResult.getData();
        if (data != null) {
            PageResult<StudentSearchVo> pageResult = new PageResult<>();
            List<StudentSearchResultDto> pageDataList = data.getList();
            List<StudentSearchVo> list = convertStudentSearchVo(pageDataList);
            pageResult.setTotal(data.getTotal());
            pageResult.setList(list);

            baseResponse.setData(pageResult);
        }
        return baseResponse;
    }

    private List<StudentSearchVo> convertStudentSearchVo(List<StudentSearchResultDto> studentSearchResultDtoList) {
        if (CollectionUtil.isEmpty(studentSearchResultDtoList)) {
            return new ArrayList<>();
        }
        int size = studentSearchResultDtoList.size();
        List<StudentSearchVo> list = new ArrayList<>(size);

        studentSearchResultDtoList.forEach(studentDto->{
            StudentSearchVo vo = new StudentSearchVo();
            vo.setUuid(studentDto.getUuid());
            vo.setRealName(studentDto.getRealName());
            vo.setPhone(studentDto.getPhone());
            vo.setIdCard(studentDto.getIdCard());
            vo.setStudentNo(studentDto.getStudentNo());
            vo.setRegionTreeName(studentDto.getRegionTreeName());
            vo.setSchoolsName(studentDto.getSchoolsName());
            vo.setClassesName(studentDto.getClassesName());
            vo.setGradesName(studentDto.getGradesName());
            vo.setRemark(studentDto.getRemark());
            vo.setStatus(studentDto.getStatus());
            vo.setCreateTime(studentDto.getCreateTime());
            list.add(vo);

        });
        return list;
    }
    //查询
    @HttpRequestPrintLog(printHeader = true)
    @GetMapping("/get/detail/byUuid")
    public BaseResponse<StudentDetailVo> getDetail(@RequestParam("uuid") Integer uuid) {
        BaseResponse<StudentDetailVo> baseResponse = backendStudentService.getDetail(uuid);
        return baseResponse;
    }

    //修改
    @HttpRequestPrintLog(printHeader = true)
    @PutMapping("/edit/detail")
    public BaseResponse<Boolean> editDetail(@RequestBody @Valid StudentUpdateParam studentUpdateParam) {
         final String methodName = "请求编辑学生接口";
            log.info("[{}] [请求参数] [studentUpdateParam:{}]", methodName,JSONUtil.toJsonStr(studentUpdateParam));

        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有修改学生权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        BaseResponse<Boolean> viewRangeWithinRes = this.isOfficeDataViewRangeWithin(loginInfo, studentUpdateParam.getOfficeGradeClass(), methodName);
        if (BaseResponseUtil.isError(viewRangeWithinRes)) {
            log.warn("[{}] [结束] [viewRangeWithinRes:{}] [studentUpdateParam:{}]", methodName,JSONUtil.toJsonStr(viewRangeWithinRes),JSONUtil.toJsonStr(studentUpdateParam));
            return viewRangeWithinRes;
        }

        if (StringUtils.isEmpty(studentUpdateParam.getPhone())) {
            studentUpdateParam.setPhone(null);
        }
        try {
            BaseResponse<Boolean> baseResponse = backendStudentService.editDetail(studentUpdateParam);
            return baseResponse;
        } catch (KtsRepeatException e) {
            throw e;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [studentUpdateParam:%s]", methodName, JSONUtil.toJsonStr(studentUpdateParam));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(),"操作失败");
    }

    //设置状态-激活
    @PutMapping("/edit/status/enabled")
    public BaseResponse<Boolean> editStatusEnabled(@Param("uuid") Integer uuid) {
        BaseResponse<Boolean> baseResponse = backendStudentService.editStatusEnabled(uuid);
        return baseResponse;
    }

    //设置状态太-冻结
    @PutMapping("/edit/status/disabled")
    public BaseResponse<Boolean> editStatusDisabled(@Param("uuid") Integer uuid) {
        BaseResponse<Boolean> baseResponse = backendStudentService.editStatusDisabled(uuid);
        return baseResponse;
    }

    //批量设置状态-激活
    @PutMapping("/edit/status/enabled/batch")
    public BaseResponse<Boolean> batchEditStatusEnabled(@RequestBody  Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,true,STUDENT_SOURCE.getName());
        return baseResponse;
    }

    //批量设置状态批量-冻结
    @PutMapping("/edit/status/disabled/batch")
    public BaseResponse<Boolean> batchEditStatusDisabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,false,STUDENT_SOURCE.getName());
        return baseResponse;
    }

    // 批量导入
    @PostMapping("/import/excel")
    public BaseResponse<ImportResultData> batchCreateForImportExcel(@RequestBody @Valid List<StudentExcelImportParam> importParams,
                                                                    @RequestHeader(HeaderParamName.USER_ID) Integer backendLoginUserId) {
        BaseResponse<ImportResultData> importResultDataBaseResponse = backendStudentService.batchCreateForImportExcel(importParams,backendLoginUserId);
        return importResultDataBaseResponse;
    }

    @GetMapping("/download/import-errorInfo")
    public void batchCreateForImportExcel(@RequestParam("downloadKey") String downloadKey,
                                                                    @RequestHeader(HeaderParamName.USER_ID) Integer backendLoginUserId, HttpServletResponse httpResource) {

        BaseResponse<ImportResultData> importResultDataBaseResponse = null;
        try {
            String fileName = format("学生批量导入错误信息-%s.%s", DateUtil.parseDateToStr(new Date(),DateUtil.DATE_TIME_FORMAT_YYYYMMDDHHMISSSSS),ExportExcelUtils.EXCEL_TYPE_NAME);
            httpResource.setHeader("content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            // 下载文件的默认名称
            httpResource.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "utf-8"));

            ServletOutputStream outputStream = httpResource.getOutputStream();
             backendStudentService.downloadImportErrorInfoExcel(outputStream,downloadKey,backendLoginUserId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 下载导入模板
     * @return
     */
    @GetMapping("/download/import-template")
    public  BaseResponse<String> downloadImportTemplate(){
        return BaseResponse.success(importTemplateProperties.getStudentUrl());
    }
}
