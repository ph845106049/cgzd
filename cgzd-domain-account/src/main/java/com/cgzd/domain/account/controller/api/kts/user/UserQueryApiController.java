package com.cgzd.domain.account.controller.api.kts.user;

import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.account.vo.kts.userdata.feign.UserPhoneVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author wangnan
 * @create 2022/3/14
 */
@Slf4j
@RestController
@RequestMapping("/account/api/kts/user")
public class UserQueryApiController {

    @Resource
    private KtsUserService ktsUserService;
    @PostMapping("/batch/get/userPhoneInfo/ByIds")
    public BaseResponse<List<UserPhoneVo>> getUserPhoneInfoListByUserIds(@RequestBody Set<Integer> userIds){
        List<KtsUsers> userList = ktsUserService.getUserByIds(userIds);
        List<UserPhoneVo> userPhoneVos = convertUserPhoneVo(userList);
        return BaseResponse.success(userPhoneVos);
    }

    private List<UserPhoneVo> convertUserPhoneVo(List<KtsUsers> userList) {
        if (CollectionUtils.isEmpty(userList)) {
            return new ArrayList<>();
        }
        List<UserPhoneVo> userPhoneVos = new ArrayList<>(userList.size());
        for (KtsUsers ktsUsers : userList) {
            UserPhoneVo userPhoneVo = new UserPhoneVo();
            userPhoneVo.setId(ktsUsers.getId());
            userPhoneVo.setPhone(ktsUsers.getPhone());

            userPhoneVos.add(userPhoneVo);
        }
        return userPhoneVos;
    }
}
