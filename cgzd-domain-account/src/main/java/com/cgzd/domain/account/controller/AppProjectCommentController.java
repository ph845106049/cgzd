package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.AppProjectCommentDto;
import com.cgzd.common.account.vo.AppProjectCommentTagVo;
import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.SysProjectCommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.cgzd.common.account.enums.SysProjectComment.CommentTagEnum;

import java.util.List;

/**
 * @author zzj
 * @date 2021/12/30
 * @description 用户项目评价控制层
 */
@Slf4j
@RestController
@RequestMapping("/app/project_comment")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppProjectCommentController {

    private final SysProjectCommentService projectCommentService;


    /**
     * @description 新增项目评价
     * @author zzj
     * @param projectCommentDto
     * @updateTime 2021/12/30
     * @return
     */
    @PostMapping("/add/v1")
    public BaseResponse<Boolean> add(@RequestBody @Validated AppProjectCommentDto projectCommentDto) {

        try{
            return projectCommentService.add(projectCommentDto);
        }catch(Exception exception)
        {
            log.error("发生异常：{}",exception.toString());
            return BaseResponse.error(99996,exception.getMessage());
        }
    }

    /**
     * @description 验证用户是否有评价权限
     * @author zxz
     * @param projectId
     * @updateTime 2021/12/30
     * @return
     */
    @GetMapping("/check/v1")
    public BaseResponse<Boolean> check(@RequestParam("project_id") String projectId) {
    	return projectCommentService.check(projectId);
    }

    /**
     * @description 项目评价详情
     * @author zzj
     * @param id
     * @updateTime 2021/12/30
     * @return
     */
//    @GetMapping("/detail/v1/{id}")
//    public BaseResponse<AddressVO> detail(@PathVariable String id) {
//    	return projectCommentService.findById(id);
//    }


    /**
     * @description 项目评价列表
     * @author zzj
     * @updateTime 2021/12/30
     * @return
     */
    @GetMapping("/list/v1")
    public BaseResponse<List<AppProjectCommentVo>> list(@RequestParam("project_id") String projectId) {
    	return projectCommentService.list(projectId);
    }

    /**
     * @description 项目评价标签列表
     * @author zzj
     * @updateTime 2021/12/30
     * @return
     */
    @GetMapping("/tag_list/v1")
    public BaseResponse<List<AppProjectCommentTagVo>> tagList() {
        return projectCommentService.tagList();
    }
}
