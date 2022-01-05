package com.cgzd.domain.account.controller;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.AppProjectCommentDto;
import com.cgzd.common.account.vo.AppProjectCommentTagVo;
import com.cgzd.common.account.dto.projectcomment.AppCommentQueryDto;
import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.SysProjectCommentService;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
            return BaseResponse.error(CodeConsEnum.OPERATE_ERROR.getCode(),exception.getMessage());
        }
    }

    /**
     * @description 验证用户是否有评价权限
     * @author zzj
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
    @GetMapping("/detail/v1/{id}")
    public BaseResponse<AppProjectCommentVo> detail(@PathVariable String id) {
    	return projectCommentService.findByIdForApp(id);
    }


    /**
     * @description 项目评价列表
     * @author zzj
     * @updateTime 2021/12/30
     * @return
     */
    @RequestMapping(path = "/list/v1/{pid}",method = RequestMethod.GET)
    public BaseResponse<PageInfo<AppProjectCommentVo>> list(
            @PathVariable("pid") String pid ,
            AppCommentQueryDto queryDto) {
        try{
            log.info("query data:{}",queryDto.toString());
            return projectCommentService.list(pid,queryDto);
        }catch(Exception error){
            log.error("系统错误:" + error.getMessage(),error);
            throw new CgzdBaseException(error.getMessage());
        }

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
