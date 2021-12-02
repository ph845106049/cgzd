package com.cgzd.domain.account.controller;


import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.SysStudentTagBatchDto;
import com.cgzd.common.account.dto.SysStudentTagDto;
import com.cgzd.common.account.vo.SysStudentTagItemVo;
import com.cgzd.domain.account.service.SysStudentTagService;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * 学员标签管理
 *
 * @author haoran.wu
 * @date 2021-11-19
 */

@RestController
@RequestMapping("/account/studentTag")
@Slf4j
public class SysStudentTagController {

    @Resource
    private SysStudentTagService sysStudentTagService;

    /**
     * 创建学员标签
     * @param dto 学员标签
     * @return success or error
     */
    @PostMapping("/system/create/v1")
    public <T> BaseResponse<T> create(@RequestBody @Valid SysStudentTagDto dto) {
        log.info("create a student tag, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            sysStudentTagService.create(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 创建或更新学员标签列表
     * @param dto 学员标签列表
     * @return success or error
     */
    @PostMapping("/system/createOrUpdate/v1")
    public <T> BaseResponse<T> createOrUpdate(@RequestBody @Valid SysStudentTagBatchDto dto) {
        log.info("create or update student tag list, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            sysStudentTagService.createOrUpdate(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 根据id删除学员标签
     * @param id 学员标签id
     * @return success or error
     */
    @DeleteMapping("/system/delete/v1/{id}")
    public <T> BaseResponse<T> deleteById(@PathVariable String id) {
        log.info("delete student tag by id, id = {}", id);
        return result(() -> {
            sysStudentTagService.deleteById(Long.valueOf(id));
            return BaseResponse.success();
        });
    }

    /**
     * 根据学员id查询学员标签列表
     * @param id 学员id
     * @return 学员标签列表
     */
    @GetMapping("/system/getTagList/v1/student/{id}")
    public BaseResponse<List<SysStudentTagItemVo>> getStudentTagList(@PathVariable String id) {
        log.info("get student tag list by student_id, student_id = {}", id);
        return result(() -> BaseResponse.success(sysStudentTagService.getStudentTagList(Long.valueOf(id))));
    }

    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
