package com.cgzd.domain.account.component.kts;

import cn.hutool.json.JSONUtil;
import com.cgzd.domain.account.entity.kts.notification.KtsNotifications;
import com.cgzd.domain.account.mapper.kts.notification.KtsNotificationsMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/3/28
 */
@Slf4j
@Component
public class KtsNotificationsComponent {
    @Resource
    private KtsNotificationsMapper ktsNotificationsMapper;

    @Data
    public  static class KtsNotificationsInfo {
        private String id;
        private String type;
        private String notifiableType;
        private Long notifiableId;
//        private Date readAt;
//        private Date createdAt;
//        private Date updatedAt;
        private String dataJsonStr;
        private DataBase dataInfo;
    }
    @Data
    public static  class  DataBase{

        @Data
        public static  class OtherData{
                private Integer id ;
                private String is_jump;
        }

        private  String title;
        private String cover;
        private String content;
        private String created_at;
        private String target_type;
        private Integer target_id;
        private OtherData other_data;
    }

    public KtsNotificationsInfo getById(String id) {
        final String methodName = "根据id获得通知信息";
        if (StringUtils.isEmpty(id)) {
               log.warn("[{}] [结束] [参数为空]", methodName);
            return null;
        }
        try {
            log.info("[{}] [请求参数] [id:{}]", methodName, id);
            KtsNotifications ktsNotifications = ktsNotificationsMapper.selectByPrimaryKey(id);
            KtsNotificationsInfo info = convertKtsNotificationsInfo(ktsNotifications);
            log.info("[{}] [完成] [info:{}] [id:{}] [ktsNotifications:{}]", methodName, JSONUtil.toJsonStr(info), id, JSONUtil.toJsonStr(ktsNotifications));
            return info;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [id:%s]", methodName, id);
            log.error(errorMsg, e);
        }
        return null;
    }

    private KtsNotificationsInfo convertKtsNotificationsInfo(KtsNotifications notifications) {
        if (notifications == null) {
            return null;
        }
        String data = notifications.getData();
        KtsNotificationsInfo info = new KtsNotificationsInfo();
        info.setId(notifications.getId());
        info.setType(notifications.getType());
        info.setNotifiableType(notifications.getNotifiableType());
        info.setNotifiableId(notifications.getNotifiableId());
        info.setDataJsonStr(data);
        DataBase dataBase = JSONUtil.toBean(data, DataBase.class,true);
        info.setDataInfo(dataBase);
        return info;
    }
}
