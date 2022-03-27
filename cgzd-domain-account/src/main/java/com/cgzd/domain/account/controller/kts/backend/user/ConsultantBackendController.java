package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantAddParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.util.kts.ConsultantUtil;
import com.cgzd.common.account.vo.kts.userdata.ConsultantDetailVo;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.config.properties.ImportTemplateProperties;
import com.cgzd.domain.account.constants.HeaderParamName;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.service.kts.backend.user.BackendConsultantService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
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

import static com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent.DataBorderEnum;

/**
 * 咨询师管理
 * @create 2022/3/2 18:29
 * @description
 */
@RestController
@Validated
@RequestMapping( "/account/kts/backend/user/consultant")
public class ConsultantBackendController  extends BackendBaseController {
    @Resource
    private BackendConsultantService backendConsultantService;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private ImportTemplateProperties importTemplateProperties;

    //添加
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody @Validated ConsultantAddParam consultantAddParam) {
         final String methodName = "添加心理咨询师";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有添加理咨询权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }

        BaseResponse<Boolean> baseResponse = backendConsultantService.add(consultantAddParam);
        return baseResponse;
    }

    //查询
    @GetMapping("/get/detail/byUuid")
    public BaseResponse<ConsultantDetailVo> getDetail(@RequestParam("uuid") Integer uuid) {

        BaseResponse<ConsultantDetailVo> baseResponse = backendConsultantService.getDetail(uuid);
        return baseResponse;
    }

    //搜索
    @PostMapping("/search")
    public  BaseResponse<PageResult<ConsultantSearchResultDto>> query(@RequestBody @Valid ConsultantSearchParam consultantsearchparam) {
         final String methodName = "咨询师列表查询";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有咨询师列表查询权限");

        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
                  log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        DataBorderEnum dataBorderEnum = loginInfo.getDataBorderEnum();
       // consultantsearchparam.setOrgIdRange(null);
        consultantsearchparam.setOfficeTreePath(null);
        if (DataBorderEnum.PATH_TREE.equals(dataBorderEnum) ) {
//            Collection<Integer> orgRange = loginInfo.getOrgRange();
//            consultantsearchparam.setOrgIdRange(orgRange);
            String officeTreePath = loginInfo.getOfficeTreePath();
            consultantsearchparam.setOfficeTreePath(officeTreePath);
            log.info("[{}] [指定查询数据范围] [officeTreePath:{}] [userId:{}] [userName:{}]",
                    methodName,officeTreePath,loginInfo.getUserId(),loginInfo.getUserName());
        }
        BaseResponse<PageResult<ConsultantSearchResultDto>> searchResult = backendConsultantService.query(consultantsearchparam);
        BaseResponse<PageResult<ConsultantSearchResultDto>> baseResponse = new BaseResponse();
        baseResponse.setCode(searchResult.getCode());
        baseResponse.setFriendlyMsg(searchResult.getFriendlyMsg());
        baseResponse.setMsg(searchResult.getMsg());
        PageResult<ConsultantSearchResultDto> data = searchResult.getData();
        if (data != null) {
            PageResult<ConsultantSearchResultDto> pageResult = new PageResult<>();
            List<ConsultantSearchResultDto> pageDataList = data.getList();
            pageResult.setTotal(data.getTotal());
            pageResult.setList(pageDataList);
            baseResponse.setData(pageResult);
        }
        return baseResponse;
    }

    /**
     * 编辑
     * @param consultantUpdateParam
     * @return
     */
    @PutMapping("/edit/detail")
    public BaseResponse<Boolean> editDetail(@RequestBody @Valid ConsultantUpdateParam consultantUpdateParam) {
        final String methodName = "编辑心理咨询师请求";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有编辑心理咨询师权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        BaseResponse<Boolean> baseResponse = backendConsultantService.editDetail(consultantUpdateParam);
        return baseResponse;
    }

    //批量设置状态-激活
    @PutMapping("/edit/status/enabled/batch")
    public BaseResponse<Boolean> batchEditStatusEnabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,true,ConsultantUtil.getIdentityRange());
        return baseResponse;
    }

    //批量设置状态批量-冻结
    @PutMapping("/edit/status/disabled/batch")
    public BaseResponse<Boolean> batchEditStatusDisabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,false,ConsultantUtil.getIdentityRange());
        return baseResponse;
    }

    // 批量导入
    @PostMapping("/import/excel")
    public BaseResponse<ImportResultData> batchCreateForImportExcel(@RequestBody  @Size(min = 1,message = "咨询师批量导入信息不能为空") List<ConsultantExcelImportParam> importParams,
                                                                    @RequestHeader(HeaderParamName.USER_ID) Integer backendLoginUserId) {
        BaseResponse<ImportResultData> importResultDataBaseResponse = backendConsultantService.batchCreateForImportExcel(importParams,backendLoginUserId);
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
            backendConsultantService.downloadImportErrorInfoExcel(outputStream,downloadKey,backendLoginUserId);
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
        return BaseResponse.success(importTemplateProperties.getConsultantUrl());
    }

    /**
     * 密码重置
     * @param uuid
     * @return
     */
    @PutMapping("/reset-password")
    public BaseResponse<Boolean> resetPassword(@RequestParam("uuid") Integer uuid){
        BaseResponse<Boolean> baseResponse = backendConsultantService.resetPassword(uuid);
        return baseResponse;
    }
}
