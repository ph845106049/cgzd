package com.cgzd.domain.account.controller;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.PayAddStudentDto;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.SysStudentDto;
import com.cgzd.common.account.dto.SysStudentNameCardDto;
import com.cgzd.common.account.dto.SysStudentSearchDto;
import com.cgzd.common.account.vo.MessageStudentVo;
import com.cgzd.common.account.vo.SysCounselorInfoVo;
import com.cgzd.common.account.vo.SysStudentItemVo;
import com.cgzd.common.account.vo.SysStudentVo;
import com.cgzd.common.base.header.BaseHeader;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.util.CodeCons;
import com.cgzd.domain.account.service.SysStudentService;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * 学员管理控制器
 *
 * @author haoran wu
 * @date 2021-11-16
 */
@RestController
@RequestMapping("/account/student")
@Slf4j
public class SysStudentController extends BaseHeader {

    @Resource
    private SysStudentService sysStudentService;


    /**
     * 支付报名课程成功后创建学员信息
     * @return success or error
     */
    @PostMapping("/system/create/student/v1")
    public BaseResponse<SysStudentVo> createStudent(@RequestBody @Validated PayAddStudentDto payAddStudentDto) {
        log.info("创建学员, userInfo = {}",payAddStudentDto);
        return result(() -> BaseResponse.success(sysStudentService.createStudent(payAddStudentDto)));
    }

    /**
     * 更新学员信息
     *
     * @param dto 入参实体
     * @return success or error
     */
    @PutMapping("/system/update/v1")
    public <T> BaseResponse<T> updateStudent(@RequestBody SysStudentDto dto) {
        log.info("update student, parameter = {}", JSONObject.toJSONString(dto));
        return result(() -> {
            sysStudentService.updateStudent(dto);
            return BaseResponse.success();
        });
    }

    /**
     * 查询学员管理分页列表
     *
     * @param dto 查询条件
     * @return 学员分页列表
     */
    @PostMapping("/system/getPageList/v1")
    public BaseResponse<PageInfo<SysStudentItemVo>> getStudentPageList(@RequestBody SysStudentSearchDto dto) {
        log.info("search student list by page, parameter = {}", JSONObject.toJSONString(dto));
        Long userId = Long.valueOf(getHeaderUserId());
        if (Objects.isNull(userId)) {
            throw new CgzdBaseException(CodeConsEnum.USER_ID_NOT_EXIST);
        }
        return result(() -> BaseResponse.success(sysStudentService.getStudentPageList(dto,userId)));
    }

    /**
     * 根据学员id查询学员信息
     *
     * @param id 学员id
     * @return 学员信息
     */
    @GetMapping("/system/get/v1/{id}")
    public BaseResponse<SysStudentVo> getStudent(@PathVariable String id) {
        log.info("get student info by student_id, id = {}", id);
        return result(() -> BaseResponse.success(sysStudentService.getStudentById(Long.valueOf(id))));
    }

    /**
     * 根据用户id查询学员信息
     *
     * @param userId 用户id
     * @return 学员信息
     */
    @GetMapping("/system/getByUserId/v1")
        public BaseResponse<SysStudentVo> getStudent(@RequestParam Long userId) {
        log.info("get student info by user_id, id = {}", userId);
        return result(() -> BaseResponse.success(sysStudentService.getStudentByUserId(userId)));
    }

    /**
     * 根据学员id查询手机号
     *
     * @param id 学员id
     * @return 手机号
     */
    @GetMapping("/system/getPhone/v1/{id}")
    public BaseResponse<String> getStudentPhone(@PathVariable Long id) {
        log.info("get student info by student_id, id = {}", id);
        return result(() -> new BaseResponse<>(CodeCons.SUCCESS_CODE, "SUCCESS", "成功",sysStudentService.getStudentPhone(id)));
    }

    /**
     * 根据学员id列表查询学员列表
     *
     * @param idList 学员idList
     * @return 学员列表
     */
    @PostMapping("/system/getList/v1")
    public BaseResponse<List<SysStudentItemVo>> getStudentsByIdList(@RequestBody List<Long> idList) {
        log.info("get student infos by student id list, idList = {}", idList);
        return result(() -> BaseResponse.success(sysStudentService.getStudentsByIdList(idList)));
    }


    private <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier) {
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

    /**
     *  修改学员真是名称和证件号码
     * @param dto
     * @return
     */
    @PostMapping("/update/student/name/card/v1")
    public  BaseResponse updateStudentNameAndCard(@RequestBody @Validated SysStudentNameCardDto dto) {
        return sysStudentService.updateStudentNameAndCard(dto);
    }

    /**
     * 发送通知-筛选学员列表
     * @param phoneOrName 手机号或者姓名
     * @param readFlag   1：已读学员  0：历史学员
     * @return
     */
    @PostMapping("/list/v1")
    public BaseResponse<PageInfo<MessageStudentVo >> getStudentList(@RequestParam(value = "pageNo",required = false ,defaultValue = "1")Integer pageNo,
                                                               @RequestParam(value = "pageSize",required = false,defaultValue = "10")Integer pageSize,
                                                               @RequestParam(value = "phoneOrName",required = false)String phoneOrName,
                                                               @RequestParam(value = "readFlag",required = false) List<String> readFlag){
        return sysStudentService.getStudentList(pageNo,pageSize,phoneOrName,readFlag);
    }

    /**
     * 发送通知-筛选学员列表
     *
     * @param idList 排除掉的学员ID集合
     * @return 学员信息集合
     */
    @PostMapping("/student/getStudentListAll/v1")
    public BaseResponse<List<MessageStudentVo>> getStudentListAll(@RequestBody List<Long> idList){
        return sysStudentService.getStudentListAll(idList);
    }

    /**
     * 获取顾问信息
     * @return
     */
    @GetMapping("/getCounselorInfo/v1")
    public BaseResponse<SysCounselorInfoVo> getSysCounselorInfo(){
        Long userId = RequestInfoUtil.getUserId();
        if (userId == null) {
            log.info("当前userId = [{}]为空", userId);
        }

        return BaseResponse.success(sysStudentService.getSysCounselorInfo(userId));
    }
}
