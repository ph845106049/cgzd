package com.cgzd.feign.account.feign;

import com.cgzd.common.account.vo.MessageStudentVo;
import com.cgzd.common.account.vo.SysStudentItemVo;
import com.cgzd.common.account.vo.SysStudentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.StudentFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

/**
 * @author haoran.wu
 * @Date 2021-11-22
 */
@FeignClient(value = "cgzd-account", fallbackFactory = StudentFeignFallback.class, path = "/account/student", contextId = "accountStudent")
public interface StudentFeign {

    /**
     * 根据学员id列表查询学员列表
     *
     * @param idList 学员idList
     * @return 学员列表
     */
    @PostMapping("/system/getList/v1")
    BaseResponse<List<SysStudentItemVo>> getStudentsByIdList(@RequestBody List<Long> idList);

    /**
     * 支付报名课程成功后创建学员信息
     *
     * @param userId       用户id
     * @param studyEndTime 学习截止日期
     * @return success or error
     */
    @PostMapping("/system/create/student/v1")
    BaseResponse<SysStudentVo> createStudent(@RequestParam("userId") String userId,
                                             @RequestParam("studyEndTime") Date studyEndTime);

    /**
     * 根据用户id查询学员信息
     *
     * @param userId 用户id
     * @return 学员信息
     */
    @GetMapping("/system/getByUserId/v1")
    BaseResponse<com.cgzd.common.account.vo.SysStudentVo> getStudent(@RequestParam("userId") Long userId);

    /**
     * 发送通知-筛选学员列表
     *
     * @param idList 排除掉的学员ID集合
     * @return 学员信息集合
     */
    @PostMapping("/student/getStudentListAll/v1")
    BaseResponse<List<MessageStudentVo>> getStudentListAll(@RequestBody List<Long> idList);

}
