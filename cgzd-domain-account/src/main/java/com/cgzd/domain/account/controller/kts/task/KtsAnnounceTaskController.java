package com.cgzd.domain.account.controller.kts.task;

import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.announce.KtsAnnounceComponent;
import com.cgzd.domain.account.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/4/12
 */
@RestController
@Slf4j
@RequestMapping( "/account/kts/task/announce/remind")
public class KtsAnnounceTaskController {

    @Resource
    private KtsAnnounceComponent ktsAnnounceComponent;
    @GetMapping("/taskNotifyRemind")
    public BaseResponse  taskNotifyRemind(@RequestParam(value = "manualDate",required = false) Long manualDate,
                                          @RequestParam(value = "manualHours",required = false) Integer manualHours){
         final String methodName = "定时任务触发-站内通知";
        Date  date = new Date();
        if (manualDate != null) {
            date = new Date(manualDate);
        }
        Integer hours=manualHours;
        if (hours == null) {
            hours=24;
        }
        try {
            log.info("[{}] [manualDate:{}] [date:{}] [manualHours:{}] [hours:{}]", methodName,
                    manualDate, DateUtil.parseDateToStrDefFormat(date),
                    manualHours, hours);
            ktsAnnounceComponent.taskNotifyRemind(date, hours);
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [date:%s] [manualHours:%s] [hours:%s]", methodName,
                    manualDate, DateUtil.parseDateToStrDefFormat(date),
                    manualHours, hours);
            log.error(errorMsg, e);
        }
        return BaseResponse.success();
    }

    @GetMapping("/taskSmsRemind")
    public BaseResponse  taskSmsRemind(@RequestParam(value = "manualDate",required = false) Long manualDate,
                                          @RequestParam(value = "manualHours",required = false) Integer manualHours){
        final String methodName = "定时任务触发-短信通知";
        Date  date = new Date();
        if (manualDate != null) {
            date = new Date(manualDate);
        }
        Integer hours=manualHours;
        if (hours == null) {
            hours=3;
        }
        try {
            log.info("[{}] [manualDate:{}] [date:{}] [manualHours:{}] [hours:{}]", methodName,
                    manualDate, DateUtil.parseDateToStrDefFormat(date),
                    manualHours, hours);
            ktsAnnounceComponent.taskSmsRemind(date, hours);
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [date:%s] [manualHours:%s] [hours:%s]", methodName,
                    manualDate, DateUtil.parseDateToStrDefFormat(date),
                    manualHours, hours);
            log.error(errorMsg, e);
        }
        return BaseResponse.success();
    }
}
