package com.cgzd.domain.account.consumer.projectcomment;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.util.ruoyi.RuoYiSecurityUtils;
import com.cgzd.domain.account.entity.SysUserInfo;
import com.cgzd.domain.account.service.SysProjectCommentService;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Date;

@Slf4j
@Component
@RocketMQMessageListener(topic = "${topic.addTargetUpsTopic}",consumerGroup = "${topic.addTargetUpsGroup}")
public class AddUpNumConsumer implements RocketMQListener<String> {

    @Resource
    private SysProjectCommentService sysProjectCommentService;

    @Override
    public void onMessage(String message) {
        log.info("addTargetUps.onMessage:{}",message);

        if(ObjectUtil.isEmpty(message))
        {
            log.info("addTargetUps.onMessage:{} 点赞mq消费队列异常，message为空",message);
        }

        JSONObject jsonObject = JSONUtil.parseObj(message);

        String upTargetId = jsonObject.getStr("targetId");
        Integer upTargetType = Integer.parseInt(jsonObject.getStr("targetType"));

        // targetType 为 3 评价类型点赞
        if(upTargetType.equals(3))
        {
            Boolean handle = sysProjectCommentService.incrementUpNum(upTargetId);
            if(handle)
            {
                log.info("project_comment_id={} 添加点赞mq处理成功",upTargetId);
            }else{
                log.error("project_comment_id={} 添加点赞mq处理失败",upTargetId);
            }
        }

    }
}
