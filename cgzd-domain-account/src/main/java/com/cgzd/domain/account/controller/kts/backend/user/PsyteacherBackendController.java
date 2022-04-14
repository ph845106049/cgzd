package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.util.kts.PsyTeacherUtil;
import com.cgzd.common.account.vo.kts.userdata.PsyteacherDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.service.kts.backend.user.BackendPsyteacherService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.util.BaseResponseUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collection;
import java.util.List;

/**
 * 咨询老师管理
 * @create 2022/3/2 18:29
 * @description
 */
@RestController
@Validated
@RequestMapping( "/account/kts/backend/user/psyteacher")
public class PsyteacherBackendController  extends BackendBaseController {
    @Resource
    private BackendPsyteacherService backendPsyteacherService;
    @Resource
    private KtsUserDataService userDataService;

    //添加
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody @Validated PsyteacherAddParam psyteacherAddParam) {
         final String methodName = "添加心理老师请求";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有添加心理老师权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }

        BaseResponse<Boolean> viewRangeWithinRes = this.isOfficeDataViewRangeWithin(loginInfo, psyteacherAddParam.getOfficeGradeClass(), methodName);
        if (BaseResponseUtil.isError(viewRangeWithinRes)) {
            log.warn("[{}] [结束] [viewRangeWithinRes:{}] [psyteacherAddParam:{}]",
                    methodName,JSONUtil.toJsonStr(viewRangeWithinRes),JSONUtil.toJsonStr(psyteacherAddParam));
            return viewRangeWithinRes;
        }

        BaseResponse<Boolean> baseResponse = backendPsyteacherService.add(psyteacherAddParam);
        return baseResponse;
    }

    //查询
    @GetMapping("/get/detail/byUuid")
    public BaseResponse<PsyteacherDetailVo> getDetail(@RequestParam("uuid") Integer uuid) {
        BaseResponse<PsyteacherDetailVo> baseResponse = backendPsyteacherService.getDetail(uuid);
        return baseResponse;
    }

    //搜索
    @PostMapping("/search")
    public  BaseResponse<PageResult<PsyteacherSearchResultDto>> query(@RequestBody @Valid PsyteacherSearchParam psyteacherSearchParam) {
         final String methodName = "查询心理老师列表";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有心理老师列表查询权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        String officeTreePath = loginInfo.getOfficeTreePath();
        KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum = loginInfo.getDataBorderEnum();
        psyteacherSearchParam.setOfficeTreePath(null);
        if (KtsBackendDataBorderForRoleComponent.DataBorderEnum.PATH_TREE.equals(dataBorderEnum)) {
            psyteacherSearchParam.setOfficeTreePath(officeTreePath);
            log.info("[{}] [指定查询数据范围] [officeTreePath:{}] [userId:{}] [userName:{}]",
                    methodName,officeTreePath,loginInfo.getUserId(),loginInfo.getUserName());
        }
        BaseResponse<PageResult<PsyteacherSearchResultDto>> searchResult = backendPsyteacherService.query(psyteacherSearchParam);

        BaseResponse<PageResult<PsyteacherSearchResultDto>> baseResponse = new BaseResponse();
        baseResponse.setCode(searchResult.getCode());
        baseResponse.setFriendlyMsg(searchResult.getFriendlyMsg());
        baseResponse.setMsg(searchResult.getMsg());
        PageResult<PsyteacherSearchResultDto> data = searchResult.getData();
        if (data != null) {
            PageResult<PsyteacherSearchResultDto> pageResult = new PageResult<>();
            List<PsyteacherSearchResultDto> pageDataList = data.getList();
            pageResult.setTotal(data.getTotal());
            pageResult.setList(pageDataList);
            baseResponse.setData(pageResult);
        }
        return baseResponse;
    }

    /**
     * 编辑
     * @param psyteacherUpdateParam
     * @return
     */
    @PutMapping("/edit/detail")
    public BaseResponse<Boolean> editDetail(@RequestBody @Valid PsyteacherUpdateParam psyteacherUpdateParam) {
         final String methodName = "编辑心理老师请求";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有编辑心理老师权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        BaseResponse<Boolean> viewRangeWithinRes = this.isOfficeDataViewRangeWithin(loginInfo, psyteacherUpdateParam.getOfficeGradeClass(), methodName);
        if (BaseResponseUtil.isError(viewRangeWithinRes)) {
            log.warn("[{}] [结束] [viewRangeWithinRes:{}] [psyteacherUpdateParam:{}]",
                    methodName,JSONUtil.toJsonStr(viewRangeWithinRes),JSONUtil.toJsonStr(psyteacherUpdateParam));
            return viewRangeWithinRes;
        }
        BaseResponse<Boolean> baseResponse = backendPsyteacherService.editDetail(psyteacherUpdateParam);
        return baseResponse;
    }

    //批量设置状态-激活
    @PutMapping("/edit/status/enabled/batch")
    public BaseResponse<Boolean> batchEditStatusEnabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,true, PsyTeacherUtil.getIdentityRange());
        return baseResponse;
    }

    //批量设置状态批量-冻结
    @PutMapping("/edit/status/disabled/batch")
    public BaseResponse<Boolean> batchEditStatusDisabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = userDataService.batchEditStatus(uuids,false,PsyTeacherUtil.getIdentityRange());
        return baseResponse;
    }

}
