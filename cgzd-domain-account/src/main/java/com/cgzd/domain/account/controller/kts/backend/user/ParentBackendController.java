package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.annotate.HttpRequestPrintLog;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ParentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.domain.account.service.kts.backend.user.BackendParentService;
import com.cgzd.domain.account.util.BaseResponseUtil;
import com.google.common.collect.Lists;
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
 * 用户管理->家长管理
 * @author wangnan
 * @create 2022/1/19
 */
@RestController
@RequestMapping("/account/kts/backend/user/parent")
public class ParentBackendController  extends BackendBaseController {
    @Resource
    private BackendParentService backendParentService;

    //添加
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody @Valid ParentAddParam parentStudentInfo) {
         final String methodName = "添加家长请求";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有添加家长权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName,JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        ParentStudentInfo studentInfo = parentStudentInfo.getStudentInfo();
        BaseResponse<Boolean> viewRangeWithinRes = this.isOfficeDataViewRangeWithin(loginInfo, studentInfo.getOfficeGradeClass(), methodName);
        if (BaseResponseUtil.isError(viewRangeWithinRes)) {
            log.warn("[{}] [结束] [viewRangeWithinRes:{}] [parentStudentInfo:{}]",
                    methodName,JSONUtil.toJsonStr(viewRangeWithinRes),JSONUtil.toJsonStr(parentStudentInfo));
            return viewRangeWithinRes;
        }

        BaseResponse<Boolean> baseResponse = backendParentService.add(parentStudentInfo);
        return baseResponse;
    }

    //搜索
    @PostMapping("/search")
    public  BaseResponse<PageResult<ParentSearchResultDto>> query(@RequestBody @Valid ParentSearchParam parentStudentInfo) {
         final String methodName = "家长列表查询";
        LoginInfoDto loginInfo = getLoginInfo();
        BaseResponse authority = this.isDataAuthority(loginInfo, "没有家长师列表查询权限");
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(authority.getCode())) {
            log.warn("[{}] [结束] [authority:{}] [loginInfo:{}]", methodName, JSONUtil.toJsonStr(authority),JSONUtil.toJsonStr(loginInfo));
            return authority;
        }
        String officeTreePath = loginInfo.getOfficeTreePath();
        KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum = loginInfo.getDataBorderEnum();
        parentStudentInfo.setOfficeTreePath(null);
        if (KtsBackendDataBorderForRoleComponent.DataBorderEnum.PATH_TREE.equals(dataBorderEnum) ) {
            parentStudentInfo.setOfficeTreePath(officeTreePath);
            log.info("[{}] [指定查询数据范围] [officeTreePath:{}] [userId:{}] [userName:{}]",
                    methodName,officeTreePath,loginInfo.getUserId(),loginInfo.getUserName());
        }
        BaseResponse<PageResult<ParentSearchResultDto>> searchResult = backendParentService.search(parentStudentInfo);

        BaseResponse<PageResult<ParentSearchResultDto>> baseResponse = new BaseResponse();
        baseResponse.setCode(searchResult.getCode());
        baseResponse.setFriendlyMsg(searchResult.getFriendlyMsg());
        baseResponse.setMsg(searchResult.getMsg());
        PageResult<ParentSearchResultDto> data = searchResult.getData();
        if (data != null) {
            PageResult<ParentSearchResultDto> pageResult = new PageResult<>();
            List<ParentSearchResultDto> pageDataList = data.getList();
            pageResult.setTotal(data.getTotal());
            pageResult.setList(pageDataList);
            baseResponse.setData(pageResult);
        }
        return baseResponse;
    }

    //查询
    @GetMapping("/get/detail/byUuid")
    public BaseResponse<ParentDetailVo> getDetail(@RequestParam("uuid") Integer uuid) {
        BaseResponse<ParentDetailVo> baseResponse = backendParentService.getDetail(uuid);
        return baseResponse;
    }

    //修改
    @HttpRequestPrintLog
    @PutMapping("/edit/detail")
    public BaseResponse<Boolean> editDetail(@RequestBody @Valid ParentUpdateParam parentStudentInfo) {
         final String methodName = "编辑家长信息请求";
        BaseResponse<Boolean> baseResponse = backendParentService.editDetail(parentStudentInfo);
        return baseResponse;
    }

    //批量设置状态-激活
    @PutMapping("/edit/status/enabled/batch")
    public BaseResponse<Boolean> batchEditStatusEnabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = backendParentService.batchEditStatus(Lists.newArrayList(uuids),true);
        return baseResponse;
    }

    //批量设置状态太-冻结
    @PutMapping("/edit/status/disabled/batch")
    public BaseResponse<Boolean> batchEditStatusDisabled(@RequestBody Collection<Integer> uuids) {
        BaseResponse<Boolean> baseResponse = backendParentService.batchEditStatus(Lists.newArrayList(uuids),false);
        return baseResponse;
    }
}
