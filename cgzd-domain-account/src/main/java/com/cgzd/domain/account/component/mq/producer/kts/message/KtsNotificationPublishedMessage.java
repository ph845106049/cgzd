package com.cgzd.domain.account.component.mq.producer.kts.message;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author wangnan
 * @create 2022/4/12
 */
@NoArgsConstructor
@Data
public class KtsNotificationPublishedMessage {

    private MessageNotifyDtoDTO notifyDto;
    @Setter(value = AccessLevel.PRIVATE)
    private String type="App\\Notifications\\System\\SystemNotification";

    private Integer notifiableId;
    @Setter(value = AccessLevel.PRIVATE)
    private String notifiableType="App\\Models\\User\\UserData";

    @NoArgsConstructor
    @Data
    public static class MessageNotifyDtoDTO {

        private Integer targetId;

        private MessageOtherDataDTO otherData;

        private String targetType;

        private String title;

        private String content;

        private String cover;

        private String createdAt;

        private String isJump;

        @NoArgsConstructor
        @Data
        public static class MessageOtherDataDTO {
            private Integer id;

            private String isJump;
        }
    }

    /**
     * type: 类型（系统消息固定为”App\Notifications\System\SystemNotification“）
     * notifiableType：提醒人类型（固定用户为”App\Models\User\UserData“）
     */
    public static KtsNotificationPublishedMessage generatorMessage(){
        KtsNotificationPublishedMessage message = new KtsNotificationPublishedMessage();
        return message;
    }

    public static MessageNotifyDtoDTO.MessageOtherDataDTO generatorOtherDataDTO(){
        return new MessageNotifyDtoDTO.MessageOtherDataDTO();
    }
}
