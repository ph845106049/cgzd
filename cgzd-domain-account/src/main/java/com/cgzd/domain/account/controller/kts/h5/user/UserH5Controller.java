package com.cgzd.domain.account.controller.kts.h5.user;

import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.base.BaseController;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dlkang
 * @create 2022/3/3 14:08
 * @description h5用户相关接口
 */
@RestController
@Slf4j
@RequestMapping("/kts/h5/user")
public class UserH5Controller extends BaseController {

    @Autowired
    private KtsH5UserService ktsH5UserService;

    @GetMapping("/detail")
    public BaseResponse<UserDetailCard> userDetail() {

        Long userId = Long.valueOf(getHeader(BaseController.USER_ID));
        String source = getHeader(BaseController.USER_SOURCE);

        log.info("UserH5Controller-userDetail,prams[userId:{},source:{}]",userId,source);
        return BaseResponse.success(ktsH5UserService.userDetail(userId, source));
    }
}
