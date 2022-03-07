package com.cgzd.domain.account.controller.kts.backend.user;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.backend.user.LoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author cgzd
 * @version 1.0
 * @ClassName: LoginController
 * @description: TODO
 * @date 2022/3/7 15:06
 */
@Slf4j
@RestController
@RequestMapping("/loginAccount")
@RefreshScope
public class LoginController {


    @Autowired
    private LoginService loginService;


    /**
     * @description: 获取登录信息
     * @author cgzd
     * @date 2022/3/7 15:10
     * @version 1.0
     */
    @PostMapping("/getKtsUserInfo/v1")
    public BaseResponse<AppUserInfoVo> getKtsUserInfo(@RequestBody AppUserInfoDto dto) {
        return loginService.getKtsUserInfo(dto);
    }
}