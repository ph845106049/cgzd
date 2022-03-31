package com.cgzd.domain.account.controller.kts.h5.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.annotate.HttpRequestPrintLog;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.h5.UserDataEditReq;
import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyContact;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.base.BaseController;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import static java.lang.String.format;

/**
 * @author dlkang
 * @create 2022/3/3 14:08
 * @description h5用户相关接口
 */
@RestController
@Slf4j
@HttpRequestPrintLog(printHeader = true)
@RequestMapping("/kts/h5/user")
public class UserH5Controller extends BaseController {

    @Autowired
    private KtsH5UserService ktsH5UserService;

    /**
     * http://47.75.165.165:38868/project/81/interface/api/4560
     * 用户详情
     *
     * @return
     */
    @HttpRequestPrintLog(printHeader = true)
    @GetMapping("/detail")
    public BaseResponse<UserDetailCard> userDetail() {
        final String methodName = "H5获得个人详情";
        String uuid=null;
        String source=null;
        try {
             uuid = getHeader(BaseController.USER_DATA_UUID);
             source = getHeader(BaseController.USER_SOURCE);
            log.info("[{}] [请求参数] [uuid:{}] [source:{}]", methodName, uuid, source);
            return BaseResponse.success(ktsH5UserService.userDetail(uuid, source));
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [uuid:%s] [source:%s]", methodName, uuid, source);
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE);
    }

    /**
     * 通过uuid获取用户详情
     * http://47.75.165.165:38868/project/81/interface/api/4806
     *
     * @param uuid
     * @return
     */
    @GetMapping("/one")
    public BaseResponse<UserDetailCard> userDetail(@RequestParam("uuid") String uuid) {
        final String methodName = "获取预约用户信息";
        log.info("UserH5Controller-userDetail,prams[uuid:{},source:{}]", uuid);

        try {
            UserDetailCard userDetailCard = ktsH5UserService.userDetail(uuid);
            log.info("[{}] [完成] [userDetailCard:{}]", methodName, JSONUtil.toJsonStr(userDetailCard));
            return BaseResponse.success(userDetailCard);
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [uuid:%s]", methodName, uuid);
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE);
    }


    /**
     * 修改用户信息
     * http://47.75.165.165:38868/project/81/interface/api/4551
     *
     * @param userDataEditReq
     * @return
     */
    @PostMapping("/edit")
    public BaseResponse userEdit(@RequestBody UserDataEditReq userDataEditReq) {
        final String methodName = "H5-修改用户信息";
        String uuid = getHeader(BaseController.USER_DATA_UUID);
        userDataEditReq.setUuid(uuid);
        log.info("[{}] [请求参数] [headerUserDataUUID:{}] [userDataEditReq:{}]", methodName, uuid, JSONUtil.toJsonStr(userDataEditReq));
        try {
            ktsH5UserService.userEdit(userDataEditReq);
            log.info("[{}] [完成] [userDataEditReq:{}]", methodName,JSONUtil.toJsonStr(userDataEditReq));
            return BaseResponse.success();
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [uuid:%s] [userDataEditReq:%s]", methodName, uuid, JSONUtil.toJsonStr(userDataEditReq));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE);
    }


    /**
     * 查询紧急联系人信息
     * http://47.75.165.165:38868/project/81/interface/api/4218
     * 预约下单会填写紧急联系人（写、读） 咨询师接单(写、读)
     *
     * @return
     */
    @GetMapping("/emergencyContact")
    public BaseResponse<UserEmergencyContact> queryEmergencyContact() {
        final String methodName = "查询紧急联系人信息";
        String uuid = getHeader(BaseController.USER_DATA_UUID);

        try {
            UserEmergencyContact userEmergencyContact = ktsH5UserService.queryEmergencyContact(uuid);
            log.info("[{}] [完成] [userEmergencyContact:{}] [uuid:%s]", methodName, JSONUtil.toJsonStr(userEmergencyContact), uuid);

            return BaseResponse.success(userEmergencyContact);
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [uuid:%s]", methodName, JSONUtil.toJsonStr(uuid));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE);
    }

}
