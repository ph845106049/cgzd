package com.cgzd.domain.account.consumer.projectcomment;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cgzd.domain.account.service.SysProjectCommentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@RocketMQMessageListener(topic = "${topic.deleteTargetUpsTopic}",consumerGroup = "${topic.deleteTargetUpsGroup}")
public class DeleteUpNumConsumer implements RocketMQListener<String> {

    @Resource
    private SysProjectCommentService sysProjectCommentService;

    @Override
    public void onMessage(String message) {
        log.info("deleteTargetUps.onMessage:{}",message);

        if(ObjectUtil.isEmpty(message))
        {
            log.info("deleteTargetUps.onMessage:{} 点赞mq消费队列异常，message为空",message);
        }

        JSONObject jsonObject = JSONUtil.parseObj(message);

        String upTargetId = jsonObject.getStr("targetId");
        Integer upTargetType = Integer.parseInt(jsonObject.getStr("targetType"));

        // targetType 为 3 评价类型点赞
        if(upTargetType.equals(3))
        {
            Boolean handle = sysProjectCommentService.decrementUpNum(upTargetId);
            if(handle)
            {
                log.info("project_comment_id={} 取消点赞mq处理成功",upTargetId);
            }else{
                log.error("project_comment_id={} 取消点赞mq处理失败",upTargetId);
            }
        }

    }
}
