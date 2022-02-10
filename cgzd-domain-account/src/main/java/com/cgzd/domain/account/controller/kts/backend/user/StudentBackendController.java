package com.cgzd.domain.account.controller.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.backend.user.BackendStudentService;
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

/**
 * 用户管理->学生观念里
 * @author wangnan
 * @create 2022/1/19
 */
@Slf4j
@RestController
@RequestMapping("/account/kts/backend/user")
public class StudentBackendController {

    @Resource
    private BackendStudentService backendStudentService;
    //添加
    @PostMapping("/student/add")
    public BaseResponse<Boolean> add(@RequestBody @Valid StudentAddParam studentAddParam) {
        BaseResponse<Boolean> baseResponse = backendStudentService.add(studentAddParam);
        return baseResponse;
    }

    //搜索
    @PostMapping("/student/search")
    public  BaseResponse<PageResult<StudentSearchResultDto>> query(@RequestBody @Valid StudentSearchParam studentSearchParam) {
        BaseResponse<PageResult<StudentSearchResultDto>> baseResponse = backendStudentService.search(studentSearchParam);
        return baseResponse;
    }

    //查询
    @GetMapping("/student/get/detail/byUuid")
    public BaseResponse<StudentDetailVo> getDetail(@RequestParam("uuid") Integer uuid) {
        BaseResponse<StudentDetailVo> baseResponse = backendStudentService.getDetail(uuid);
        return baseResponse;
    }

    //修改
    @PutMapping("/student/edit/detail")
    public BaseResponse<Boolean> editDetail(@RequestBody @Valid StudentUpdateParam studentUpdateParam) {
        BaseResponse<Boolean> baseResponse = backendStudentService.editDetail(studentUpdateParam);
        return baseResponse;
    }

    //设置状态
    @PutMapping("/student/edit/status")
    public BaseResponse<Long> editStatus(@RequestBody @Valid StudentAddParam studentAddParam) {
        return BaseResponse.success(1L);
    }

}
