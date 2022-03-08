package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.core.collection.CollectionUtil;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentUpdateParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ParentDetailVo;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.account.vo.kts.userdata.StudentSearchVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.backend.user.BackendParentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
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
import java.util.ArrayList;
import java.util.List;

/**
 * 用户管理->家长管理
 * @author wangnan
 * @create 2022/1/19
 */
@Slf4j
@RestController
@RequestMapping("/account/kts/backend/user/parent")
public class ParentBackendController {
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
            List<ParentSearchResultDto> pageDataList = data.getPageDataList();
            List<ParentSearchResultDto> list =null ; //convertStudentSearchVo(pageDataList);
            pageResult.setTotal(data.getTotal());
            pageResult.setPageDataList(list);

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
            vo.setReadName(studentDto.getReadName());
            vo.setPhone(studentDto.getPhone());
            vo.setIdCard(studentDto.getIdCard());
            vo.setStudentNo(studentDto.getStudentNo());
            vo.setRegionTreeName(studentDto.getGradesName());
            vo.setSchoolsName(studentDto.getSchoolsName());
            vo.setClassesName(studentDto.getClassesName());
            vo.setGradesName(studentDto.getGradesName());
            vo.setRemark(studentDto.getRemark());
            vo.setStatus(studentDto.getStatus());
            list.add(vo);

        });
        return list;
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

    //设置状态-激活
    @PutMapping("/edit/status/enabled")
    public BaseResponse<Boolean> editStatusEnabled(@Param("uuid") Integer uuid) {
        BaseResponse<Boolean> baseResponse = backendParentService.editStatusEnabled(uuid);
        return baseResponse;
    }

    //设置状态太-冻结
    @PutMapping("/edit/status/disabled")
    public BaseResponse<Boolean> editStatusDisabled(@Param("uuid") Integer uuid) {
        BaseResponse<Boolean> baseResponse = backendParentService.editStatusDisabled(uuid);
        return baseResponse;
    }
}
