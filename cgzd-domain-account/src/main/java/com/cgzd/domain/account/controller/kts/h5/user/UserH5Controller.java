package com.cgzd.domain.account.controller.kts.h5.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.h5.UserDataEditReq;
import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyContact;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.base.BaseController;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    /**http://47.75.165.165:38868/project/81/interface/api/4560
     * 用户详情
     * @return
     */
    @GetMapping("/detail")
    public BaseResponse<UserDetailCard> userDetail() {

        String uuid = getHeader(BaseController.USER_DATA_UUID);
        String source = getHeader(BaseController.USER_SOURCE);

        log.info("UserH5Controller-userDetail,prams[uuid:{},source:{}]", uuid, source);
        return BaseResponse.success(ktsH5UserService.userDetail(uuid, source));
    }

    /**
     * 通过uuid获取用户详情
     * http://47.75.165.165:38868/project/81/interface/api/4806
     * @param uuid
     * @return
     */
    @GetMapping("/one")
    public BaseResponse<UserDetailCard> userDetail(@RequestParam("uuid") String uuid) {

        log.info("UserH5Controller-userDetail,prams[uuid:{},source:{}]", uuid);
        return BaseResponse.success(ktsH5UserService.userDetail(uuid));
    }


    /**
     * 修改用户信息
     * http://47.75.165.165:38868/project/81/interface/api/4551
     * @param userDataEditReq
     * @return
     */
    @PostMapping("/edit")
    public BaseResponse userEdit(@RequestBody UserDataEditReq userDataEditReq) {
         final String methodName = "H5-修改用户信息";
        String header = getHeader(BaseController.USER_DATA_UUID);
           log.info("[{}] [请求参数] [headerUserDataUUID:{}] [userDataEditReq]", methodName,header,JSONUtil.toJsonStr(userDataEditReq));
        log.info("UserH5Controller-userEdit,prams[userDataEditReq:{}]", JSONUtil.toJsonStr(userDataEditReq));

        userDataEditReq.setUuid(getHeader(BaseController.USER_DATA_UUID));
        ktsH5UserService.userEdit(userDataEditReq);

        return BaseResponse.success();
    }


    /**
     * 查询紧急联系人信息
     * http://47.75.165.165:38868/project/81/interface/api/4218
     * 预约下单会填写紧急联系人（写、读） 咨询师接单(写、读)
     * @return
     */
    @GetMapping("/emergencyContact")
    public BaseResponse<UserEmergencyContact> queryEmergencyContact(){

        String uuid = getHeader(BaseController.USER_DATA_UUID);
        log.info("UserH5Controller-userDetail,prams[uuid:{},source:{}]", uuid);

        return BaseResponse.success(ktsH5UserService.queryEmergencyContact(uuid));
    }

}
