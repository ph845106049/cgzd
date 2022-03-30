package com.cgzd.domain.account.controller.kts.h5.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.annotate.HttpRequestPrintLog;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.h5.UserDataEditReq;
import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyContact;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.kts.announcement.AnnouncementApplyVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.base.BaseController;
import com.cgzd.domain.account.component.kts.announce.KtsAnnounceComponent;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import static java.lang.String.format;

/**
 * 报名
 */
@RestController
@Slf4j
@HttpRequestPrintLog(printHeader = true)
@RequestMapping("/kts/h5/user/applies")
public class UserH5AppliesController extends BaseController {

    @Resource
    private KtsAnnounceComponent ktsAnnounceComponent;

    @PostMapping("/announcements/{notificationId}/applies")
    public BaseResponse<Boolean> applies(@PathVariable("notificationId") String notificationId) {
         final String methodName = "h5活动报名";
        Integer userId = getUserId();
        Integer uuid = getHeaderForUserDataUUId();
        String userSource = getUserSource();
        BaseResponse<Boolean> applies = ktsAnnounceComponent.applies(uuid, userSource, notificationId);
        return applies;
    }

    @GetMapping("/announcements/my/applies")
    public BaseResponse<PageResult<AnnouncementApplyVo>> applies(@RequestParam("page") Integer pageNum,
                                                                 @RequestParam(value = "per_page" ,required = false,defaultValue = "15") Integer pageSize) {
        final String methodName = "h5我的报名列表";
        Integer uuid = getHeaderForUserDataUUId();
        BaseResponse<PageResult<AnnouncementApplyVo>> pageResultBaseResponse = ktsAnnounceComponent.listApplies(uuid, pageNum, pageSize);
        return pageResultBaseResponse;
    }
}
