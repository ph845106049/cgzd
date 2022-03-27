package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.util.kts.TeacherUtil;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.TeacherDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import com.cgzd.domain.account.config.properties.ImportTemplateProperties;
import com.cgzd.domain.account.constants.HeaderParamName;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.service.kts.backend.user.BackendTeacherService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.util.BaseResponseUtil;
import com.cgzd.domain.account.util.DateUtil;
import com.cgzd.domain.account.util.excel.ExportExcelUtils;
import org.springframework.validation.annotation.Validated;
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
import javax.validation.constraints.Size;
import java.net.URLEncoder;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * @author dlkang
 * @create 2022/3/2 18:29
 * @description
 */
@RestController
@Validated
@RequestMapping( "/account/kts/backend/user/teacher")
public class TeacherBackendController  extends BackendBaseController {
    @Resource
    private BackendTeacherService backendTeacherService;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private ImportTemplateProperties importTemplateProperties;
    //添加
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody @Validated TeacherAddParam addParam) {
         final String methodName = "添加老师请求";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有添加老师权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        BaseResponse<Boolean> viewRangeWithinRes = this.isOfficeDataViewRangeWithin(loginInfo, addParam.getOfficeGradeClass(), methodName);
        if (BaseResponseUtil.isError(viewRangeWithinRes)) {
            log.warn("[{}] [结束] [viewRangeWithinRes:{}] [addParam:{}]", methodName,JSONUtil.toJsonStr(viewRangeWithinRes),JSONUtil.toJsonStr(addParam));
            return viewRangeWithinRes;
        }
        BaseResponse<Boolean> baseResponse = backendTeacherService.add(addParam);
        return baseResponse;
    }

    //查询
    @GetMapping("/get/detail/byUuid")
    public BaseResponse<TeacherDetailVo> getDetail(@RequestParam("uuid") Integer uuid) {
        BaseResponse<TeacherDetailVo> baseResponse = backendTeacherService.getDetail(uuid);
        return baseResponse;
    }

    //搜索
    @PostMapping("/search")
    public  BaseResponse<PageResult<TeacherDetailVo>> query(@RequestBody @Valid TeacherSearchParam teacherSearchParam) {
 final String methodName = "老师列表查询请求";
        LoginInfoDto loginInfo = getLoginInfo();
        KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum = loginInfo.getDataBorderEnum();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有查询老师权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        String officeTreePath = loginInfo.getOfficeTreePath();
        teacherSearchParam.setOfficeTreePath(null);
        if (KtsBackendDataBorderForRoleComponent.DataBorderEnum.PATH_TREE.equals(dataBorderEnum)) {
            teacherSearchParam.setOfficeTreePath(officeTreePath);
               log.info("[{}] [指定查询数据范围] [officeTreePath:{}] [userId:{}] [userName:{}]",
                       methodName,officeTreePath,loginInfo.getUserId(),loginInfo.getUserName());
        }
        BaseResponse<PageResult<TeacherDetailVo>> searchResult = backendTeacherService.query(teacherSearchParam);

        BaseResponse<PageResult<TeacherDetailVo>> baseResponse = new BaseResponse();
        baseResponse.setCode(searchResult.getCode());
        baseResponse.setFriendlyMsg(searchResult.getFriendlyMsg());
        baseResponse.setMsg(searchResult.getMsg());
        PageResult<TeacherDetailVo> data = searchResult.getData();
        if (data != null) {
            PageResult<TeacherDetailVo> pageResult = new PageResult<>();
            List<TeacherDetailVo> pageDataList = data.getList();
            pageResult.setTotal(data.getTotal());
            pageResult.setList(pageDataList);
            baseResponse.setData(pageResult);
        }
        return baseResponse;
    }

    /**
     * 编辑
     * @param teacherUpdateParam
     * @return
     */
    @PutMapping("/edit/detail")
    public BaseResponse<Boolean> editDetail(@RequestBody @Valid TeacherUpdateParam teacherUpdateParam) {
         final String methodName = "编辑老师信息请求";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有编辑老师权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        BaseResponse<Boolean> viewRangeWithinRes = this.isOfficeDataViewRangeWithin(loginInfo, teacherUpdateParam.getOfficeGradeClass(), methodName);
        if (BaseResponseUtil.isError(viewRangeWithinRes)) {
            log.warn("[{}] [结束] [viewRangeWithinRes:{}] [teacherUpdateParam:{}]",
                    methodName,JSONUtil.toJsonStr(viewRangeWithinRes),JSONUtil.toJsonStr(teacherUpdateParam));
            return viewRangeWithinRes;
        }
        BaseResponse<Boolean> baseResponse = backendTeacherService.editDetail(teacherUpdateParam);
        return baseResponse;
    }

    //批量设置状态-激活
    @PutMapping("/edit/status/enabled/batch")
    public BaseResponse<Boolean> batchEditStatusEnabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,true,TeacherUtil.getIdentityRange());
        return baseResponse;
    }

    //批量设置状态批量-冻结
    @PutMapping("/edit/status/disabled/batch")
    public BaseResponse<Boolean> batchEditStatusDisabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,false,TeacherUtil.getIdentityRange());
        return baseResponse;
    }

    // 批量导入
    @PostMapping("/import/excel")
    public BaseResponse<ImportResultData> batchCreateForImportExcel(@RequestBody  @Size(min = 1,message = "批量导入信息不能为空") List<TeacherExcelImportParam> importParams,
                                                                    @RequestHeader(HeaderParamName.USER_ID) Integer backendLoginUserId) {
        BaseResponse<ImportResultData> importResultDataBaseResponse = backendTeacherService.batchCreateForImportExcel(importParams,backendLoginUserId);
        return importResultDataBaseResponse;
    }

    @GetMapping("/download/import-errorInfo")
    public void batchCreateForImportExcel(@RequestParam("downloadKey") String downloadKey,
                                          @RequestHeader(HeaderParamName.USER_ID) Integer backendLoginUserId, HttpServletResponse httpResource) {

        BaseResponse<ImportResultData> importResultDataBaseResponse = null;
        try {
            String fileName =String.format("老师批量导入错误信息-%s.%s", DateUtil.parseDateToStr(new Date(),DateUtil.DATE_TIME_FORMAT_YYYYMMDDHHMISSSSS), ExportExcelUtils.EXCEL_TYPE_NAME);
            httpResource.setHeader("content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            // 下载文件的默认名称
            httpResource.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "utf-8"));

            ServletOutputStream outputStream = httpResource.getOutputStream();
            backendTeacherService.downloadImportErrorInfoExcel(outputStream,downloadKey,backendLoginUserId);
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
        return BaseResponse.success(importTemplateProperties.getTeacherUrl());
    }
}
