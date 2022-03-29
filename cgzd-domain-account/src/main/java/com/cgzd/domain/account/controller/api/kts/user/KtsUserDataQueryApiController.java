package com.cgzd.domain.account.controller.api.kts.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.feign.user.UserDataSearchParam;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/2/9
 */
@Slf4j
@RestController
@RequestMapping("/account/api/kts/userdata")
public class KtsUserDataQueryApiController {
    @Resource
    private KtsUserDataService userDataService;
    @GetMapping("/list/userData/baseInfosByUuIds")
    BaseResponse<List<KtsUserDataBaseInfoVo>> getUserDataBaseInfoByUuids(@RequestParam("uuids") Collection<Integer> uuids){
         final String methodName = "api接口-教育心理云-通过uuid批量获得用户基本信息";
        List<Integer> queryUuidsParam = uuids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        log.info("[{}] [请求参数] [uuidsSize:{}] [uuids:{}] [queryUuidsParamSize:{}] [queryUuidsParam:{}]",
                methodName, uuids.size(),
                JSONUtil.toJsonStr(uuids), queryUuidsParam.size(),
                JSONUtil.toJsonStr(queryUuidsParam));
        try {
            List<KtsUserDataBaseInfoVo> userDataBaseInfoListByIdCard =  userDataBaseInfoListByIdCard = userDataService.getUserDataBaseInfoListByUuids(queryUuidsParam);
            return BaseResponse.success(userDataBaseInfoListByIdCard);
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [uuids:%s]", methodName,JSONUtil.toJsonStr(uuids));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), "系统繁忙");
    }

    @GetMapping("/getUserDataBaseInfoByUesrId")
    BaseResponse<KtsUserDataBaseInfoVo> getUserDataBaseInfoByUesrId(@RequestParam("userId") Integer userId,@RequestParam("source") String source){
        return BaseResponse.success(userDataService.getUserDataBaseInfoByUserId(userId,source));
    }

    /**
     * 获得userData表的uuid字段集合
     * @param searchParam
     * @return
     */
    @PostMapping("/search/userDataUuidByCondition")
    BaseResponse<PageResult<Integer>> searchUserDataUuidByCondition(@RequestBody @Valid  UserDataSearchParam searchParam){
         final String methodName = "api接口-获得userData表的uuid字段集合";
        try {
               log.info("[{}] [请求参数] [searchParam:{}]", methodName,JSONUtil.toJsonStr(searchParam));
            BaseResponse<PageResult<Integer>> pageResultBaseResponse = userDataService.searchUserDataUuidByCondition(searchParam);
            log.info("[{}] [完成] [result:{}] [searchParam:{}]", methodName, JSONUtil.toJsonStr(pageResultBaseResponse), JSONUtil.toJsonStr(searchParam));
            return pageResultBaseResponse;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [searchParam:%s]", methodName,JSONUtil.toJsonStr(searchParam));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), "查询失败");
    }
}
