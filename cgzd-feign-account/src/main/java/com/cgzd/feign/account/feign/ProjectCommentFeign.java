package com.cgzd.feign.account.feign;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.vo.SysProjectCommentVo;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserInfoResultVo;
import com.cgzd.common.account.vo.SysUserItemVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.fallback.ProjectCommentFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zzj
 * @Version v1.0
 * @ClassName
 * @Date 2022/1/2 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@FeignClient(value = "cgzd-account", fallbackFactory = ProjectCommentFeignFallback.class, path = "/app/project_comment", contextId = "projectComment")
public interface ProjectCommentFeign {

    /**
     * 查询给的评价的详情
     * @param projectCommentId
     * @return
     */
    @GetMapping("/detail/v1")
    BaseResponse<SysProjectCommentVo> getProjectCommentById(@PathVariable("id") String projectCommentId);

}
