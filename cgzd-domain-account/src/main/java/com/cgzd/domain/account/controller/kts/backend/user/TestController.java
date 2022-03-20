package com.cgzd.domain.account.controller.kts.backend.user;

import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wangnan
 * @create 2022/3/19
 */
@RestController
@Slf4j
@RequestMapping( "/account/kts/backend/test")
public class TestController extends  BackendBaseController {
    @GetMapping("/testDataBorder")
    public BaseResponse testDataBorder(){
        LoginInfoDto loginInfo = getLoginInfo();

        return this.isDataAuthority(loginInfo,"tip信息");
    }
}
