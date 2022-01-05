package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.AppProjectCommentDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentAuditDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentQueryDto;
import com.cgzd.common.account.vo.AppProjectCommentTagVo;
import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.account.vo.SysProjectCommentVo;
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
 * @description 后台管理项目评价控制层
 */
@Slf4j
@RestController
@RequestMapping("/admin/project_comment")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SysProjectCommentController {

    private final SysProjectCommentService projectCommentService;

    /**
     * @description 验证用户是否有评价权限
     * @author zzj
     * @param auditDto
     * @updateTime 2021/12/30
     * @return
     */
    @PostMapping("/audit/v1")
    public BaseResponse<Boolean> audit(@RequestBody @Validated SysCommentAuditDto auditDto) {
    	return projectCommentService.audit(auditDto);
    }

    /**
     * @description 项目评价详情
     * @author zzj
     * @param id
     * @updateTime 2021/12/30
     * @return
     */
    @GetMapping("/detail/v1/{id}")
    public BaseResponse<SysProjectCommentVo> detail(@PathVariable String id) {
    	return projectCommentService.findByIdForAdmin(id);
    }


    /**
     * @description 项目评价列表
     * @author zzj
     * @updateTime 2021/12/30
     * @return
     */
    @RequestMapping(path = "/list/v1",method = RequestMethod.GET)
    public BaseResponse<PageInfo<SysProjectCommentVo>> list(@Validated SysCommentQueryDto queryDto) {
        try{
            log.info("query data:{}",queryDto.toString());
            return projectCommentService.list(queryDto);
        }catch(Exception error){
            log.error("系统错误:" + error.getMessage(),error);
            throw new CgzdBaseException(error.getMessage());
        }

    }
}
