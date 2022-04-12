package com.cgzd.domain.account.component;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.message.dto.sms.SmsUserDefined;
import com.cgzd.message.feign.MessageFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/4/12
 */
@Component
@Slf4j
public class SmsComponent {
    @Resource
    private MessageFeign messageFeign;
    //心理云
    private final  String sendTypeKts="1";

    /**
     * 心理云
     * @param phone
     * @param content
     * @param templateCode
     */
    public BaseResponse sendForKts(String phone,String content,String  templateCode){
         final String methodName = "心理云短信通知";
        SmsUserDefined smsUserDefined = new SmsUserDefined();
        smsUserDefined.setPhone(phone);
        smsUserDefined.setContent(content);
        smsUserDefined.setTemplateCode(templateCode);
        //发送类型：默认中台，1：心里云短信
        smsUserDefined.setSendType(sendTypeKts);
        try {
               log.info("[{}] [请求参数] [smsUserDefined:{}]", methodName, JSONUtil.toJsonStr(smsUserDefined));
            BaseResponse baseResponse = messageFeign.userDefined(smsUserDefined);
               log.info("[{}] [完成] [baseResponse:{}] [smsUserDefined:{}]", methodName,JSONUtil.toJsonStr(baseResponse),JSONUtil.toJsonStr(smsUserDefined));
            return baseResponse;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [smsUserDefined:%s]", methodName,JSONUtil.toJsonStr(smsUserDefined));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), "异常");
    }

    /**
     * 中台
     * @param phone
     * @param content
     * @param templateCode
     */
    public BaseResponse sendForMiddleground (String phone,String content,String  templateCode){
         final String methodName = "中台短信通知";
        SmsUserDefined smsUserDefined = new SmsUserDefined();
        smsUserDefined.setPhone(phone);
        smsUserDefined.setContent(content);
        smsUserDefined.setTemplateCode(templateCode);
        try {
            log.info("[{}] [请求参数] [smsUserDefined:{}]", methodName, JSONUtil.toJsonStr(smsUserDefined));
            BaseResponse baseResponse = messageFeign.userDefined(smsUserDefined);
            log.info("[{}] [完成] [baseResponse:{}] [smsUserDefined:{}]", methodName,JSONUtil.toJsonStr(baseResponse),JSONUtil.toJsonStr(smsUserDefined));
            return baseResponse;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [smsUserDefined:%s]", methodName,JSONUtil.toJsonStr(smsUserDefined));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), "异常");
    }
}
