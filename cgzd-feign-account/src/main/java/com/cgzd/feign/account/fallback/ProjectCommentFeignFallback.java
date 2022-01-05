package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.account.vo.SysProjectCommentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.ProjectCommentFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


/**
 * @author zzj
 * @Version v1.0
 * @ClassName
 * @Date 2022/1/2 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@Component
public class ProjectCommentFeignFallback implements FallbackFactory<ProjectCommentFeign> {

    @Override
    public ProjectCommentFeign create(Throwable throwable) {
        log.error("请求项目评价接口出错: {}", throwable.getMessage());
        return new ProjectCommentFeign() {
            @Override
            public BaseResponse<AppProjectCommentVo> detail(String projectCommentId) {
                return null;
            }

        };
    }
}
