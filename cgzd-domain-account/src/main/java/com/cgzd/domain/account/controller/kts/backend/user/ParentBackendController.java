package com.cgzd.domain.account.controller.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ParentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.base.BaseController;
import com.cgzd.domain.account.service.kts.backend.user.BackendParentService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@RestController
@RequestMapping("/account/kts/backend/user/parent")
public class ParentBackendController  extends BaseController {
    @Resource
    private BackendParentService backendParentService;

    //添加
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody @Valid ParentAddParam parentStudentInfo) {
        BaseResponse<Boolean> baseResponse = backendParentService.add(parentStudentInfo);
        return baseResponse;
    }

    //搜索
    @PostMapping("/search")
    public  BaseResponse<PageResult<ParentSearchResultDto>> query(@RequestBody @Valid ParentSearchParam parentStudentInfo) {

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
    @PutMapping("/edit/detail")
    public BaseResponse<Boolean> editDetail(@RequestBody @Valid ParentUpdateParam parentStudentInfo) {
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
