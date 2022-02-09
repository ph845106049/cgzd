package com.cgzd.domain.account.controller.api.kts.user;

import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/2/9
 */
@Slf4j
@RestController
@RequestMapping("/account/api/kts/userdata")
public class KtsUserDataQueryApiController {

    @GetMapping("/list/userData/baseInfosByUuIds")
    BaseResponse<List<KtsUserDataBaseInfoVo>> getUserDataBaseInfoByUuids(@RequestParam("uuids") Collection<Integer> uuids){
        List<Integer> queryUuidsParam = uuids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //todo: mock-data
        if (CollectionUtils.isEmpty(queryUuidsParam)) {
            return BaseResponse.success(new ArrayList<>());
        }
        List<KtsUserDataBaseInfoVo> dataList = new ArrayList<>(queryUuidsParam.size());
        for (Integer uuid : queryUuidsParam) {
            KtsUserDataBaseInfoVo userDataBaseInfoVo = new KtsUserDataBaseInfoVo();
            userDataBaseInfoVo.setUuid(uuid);
            userDataBaseInfoVo.setNickName(String.format("mock-nickName-%s",uuid));
            userDataBaseInfoVo.setRealName(String.format("mock-realName-%s",uuid));
            userDataBaseInfoVo.setAvatar(String.format("img/mock-avatar-%s.png",uuid));
            userDataBaseInfoVo.setOfficeId(32);
            userDataBaseInfoVo.setOfficeTreePath(",27,32,");
            dataList.add(userDataBaseInfoVo);
        }
        return BaseResponse.success(dataList);
    }
}
