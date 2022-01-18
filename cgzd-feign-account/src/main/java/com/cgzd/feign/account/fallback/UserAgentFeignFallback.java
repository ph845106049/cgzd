package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.dto.SysUserAgentDto;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.vo.SysUserAgentVo;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserInfoResultVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.UserAgentFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author haoran.wu
 * @Date 2021-11-22
 */
@Slf4j
@Component
public class UserAgentFeignFallback implements FallbackFactory<UserAgentFeign> {

    @Override
    public UserAgentFeign create(Throwable throwable) {

        log.error("请求学员接口出错: {}", throwable.getMessage());
        return new UserAgentFeign() {
            @Override
            public BaseResponse<SysUserAgentVo> getByAccount(String account) {
                return null;
            }

            @Override
            public <T> BaseResponse<T> createSysUserAgent(SysUserAgentDto dto) {
                return null;
            }

            @Override
            public BaseResponse<SysUserAgentVo> getSysUserAgentById(Long id) {
                return null;
            }

            @Override
            public BaseResponse<List<SysUserDictVo>> getUserNames(List<Long> agentUserIds) {
                return null;
            }

            @Override
            public SysUserInfoResultVo getEduxlySysUserInfo(SysUserInfoDto dto) {
                return null;
            }
        };
    }
}
