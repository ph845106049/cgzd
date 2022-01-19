package com.cgzd.domain.account.controller.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    //添加
    @PostMapping("/student/add")
    public BaseResponse<Long> getAppUserInfo(@RequestBody @Valid StudentAddParam studentAddParam) {

        return BaseResponse.success(1L);
    }

    //搜索
    @PostMapping("/student/query")
    public BaseResponse<Long> query(@RequestBody @Valid StudentAddParam studentAddParam) {

        return BaseResponse.success(1L);
    }

    //查询
    @GetMapping("/student/get/detail")
    public BaseResponse<Long> getDetail(@RequestBody @Valid StudentAddParam studentAddParam) {
        return BaseResponse.success(1L);
    }

    //修改
    @PutMapping("/student/edit/detail")
    public BaseResponse<Long> editDetail(@RequestBody @Valid StudentAddParam studentAddParam) {
        return BaseResponse.success(1L);
    }

    //设置状态
    @PutMapping("/student/edit/status")
    public BaseResponse<Long> editStatus(@RequestBody @Valid StudentAddParam studentAddParam) {
        return BaseResponse.success(1L);
    }

}
