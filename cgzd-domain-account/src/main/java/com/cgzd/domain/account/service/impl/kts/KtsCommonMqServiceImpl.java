package com.cgzd.domain.account.service.impl.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.KtsHitRecordsMsg;
import com.cgzd.common.assess.pojo.vo.question.AnswerListVO;
import com.cgzd.common.assess.pojo.vo.question.AppQuestionListVO;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.DateUtil;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.domain.account.entity.kts.KtsCollections;
import com.cgzd.domain.account.entity.kts.KtsSupports;
import com.cgzd.domain.account.mapper.kts.KtsCollectionsMapper;
import com.cgzd.domain.account.mapper.kts.KtsSupportsMapper;
import com.cgzd.domain.account.service.kts.KtsCommonMqService;
import com.cgzd.feign.assess.feign.AnswerFeign;
import com.cgzd.feign.assess.feign.QuestionFeign;
import com.cgzd.knowledge.KtsArticlesFeign;
import com.cgzd.knowledge.KtsCommentFeign;
import com.cgzd.knowledge.KtsMeditationFeign;
import com.cgzd.knowledge.enums.kts.TargetTypeEnum;
import com.cgzd.knowledge.vo.kts.KtsArticlesH5FeignVo;
import com.cgzd.knowledge.vo.kts.KtsCommentsVo;
import com.cgzd.knowledge.vo.kts.KtsMeditationH5FeignVo;
import com.cgzd.unique.utils.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class KtsCommonMqServiceImpl implements KtsCommonMqService {

    @Resource
    private RocketMQTemplate rocketMQTemplate;
    @Resource
    private KtsCollectionsMapper ktsCollectionsMapper;
    @Resource
    private KtsSupportsMapper ktsSupportsMapper;
    @Resource
    private HttpServletRequest request;
    @Resource
    private KtsArticlesFeign ktsArticlesFeign;
    @Resource
    private KtsMeditationFeign ktsMeditationFeign;
    @Resource
    private KtsCommentFeign ktsCommentFeign;
    @Resource
    private QuestionFeign questionFeign;
    @Resource
    private AnswerFeign answerFeign;

    @Value("${topic.ktsSupportTopic}")
    private String supportTopic;
    @Value("${topic.ktsCollectTopic}")
    private String collectTopic;
    @Value("${topic.ktsHitRecordsTopic}")
    private String ktsHitRecordsTopic;

    @Override
    public void sendSupportMsg(Msg msg) {
        String msgStr = JSONObject.toJSONString(msg);
        log.info("发送点赞mq消息，msg = {}", msgStr);
        rocketMQTemplate.convertAndSend(supportTopic, msgStr);
    }

    @Override
    public void sendSupportHitMsg(Integer id) {
        KtsSupports supports = ktsSupportsMapper.selectById(id);
        if (supports == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的点赞id:" + id);
        }
        String userAgent = request.getHeader(HttpHeaders.USER_AGENT);
        String ip = IpUtil.getIpAddr(request);
        KtsHitRecordsMsg.KtsHitRecordsMsgBuilder builder = KtsHitRecordsMsg.builder()
                .targetId(id.longValue())
                .targetType(TargetTypeEnum.LIKE.getCode())
                .targetSubId(supports.getTargetId())
                .targetSubType(supports.getTargetType())
                .agent(userAgent)
                .ip(ip);
        List<Integer> targetIds = Collections.singletonList(supports.getTargetId());
        if (TargetTypeEnum.ARTICLE.getCode().equals(supports.getTargetType())) {
            setArticleInfo(builder, targetIds);
        }
        if (TargetTypeEnum.COMMENT.getCode().equals(supports.getTargetType())) {
            setCommentInfo(builder, supports.getTargetId());
        }
        if (TargetTypeEnum.ANSWER.getCode().equals(supports.getTargetType())) {
            setAnswerInfo(builder, targetIds);
        }
        KtsHitRecordsMsg msg = builder.build();
        String msgStr = JSONObject.toJSONString(msg);
        // 发送点击消息
        rocketMQTemplate.convertAndSend(ktsHitRecordsTopic, msgStr);
        log.info("发送点赞点击消息，msg = {}", msgStr);
    }

    @Override
    public void sendCollectMsg(Msg msg) {
        String msgStr = JSONObject.toJSONString(msg);
        log.info("发送收藏mq消息，msg = {}", msgStr);
        rocketMQTemplate.convertAndSend(collectTopic, msgStr);
    }

    @Override
    public void sendCollectHitMsg(Integer id) {
        KtsCollections collections = ktsCollectionsMapper.selectById(id);
        if (collections == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的收藏id:" + id);
        }
        String userAgent = request.getHeader(HttpHeaders.USER_AGENT);
        String ip = IpUtil.getIpAddr(request);
        KtsHitRecordsMsg.KtsHitRecordsMsgBuilder builder = KtsHitRecordsMsg.builder()
                .targetId(id.longValue())
                .targetType(TargetTypeEnum.COLLECT.getCode())
                .targetSubId(collections.getTargetId())
                .targetSubType(collections.getTargetType())
                .agent(userAgent)
                .ip(ip);
        List<Integer> targetIds = Collections.singletonList(collections.getTargetId());
        if (TargetTypeEnum.ARTICLE.getCode().equals(collections.getTargetType())) {
            setArticleInfo(builder, targetIds);
        }
        if (TargetTypeEnum.MEDITATION.getCode().equals(collections.getTargetType())) {
            setMeditationInfo(builder, targetIds);
        }
        if (TargetTypeEnum.QUESTION.getCode().equals(collections.getTargetType())) {
            setQuestionInfo(builder, targetIds);
        }
        KtsHitRecordsMsg msg = builder.build();
        String msgStr = JSONObject.toJSONString(msg);
        // 发送点击消息
        rocketMQTemplate.convertAndSend(ktsHitRecordsTopic, msgStr);
        log.info("发送收藏点击消息，msg = {}", msgStr);
    }

    private void setQuestionInfo(KtsHitRecordsMsg.KtsHitRecordsMsgBuilder builder, List<Integer> targetIds) {
        List<AppQuestionListVO> questions = ResultUtil.feignResult(questionFeign::selectListByIds, targetIds, "批量查询问题信息");
        if (CollectionUtils.isEmpty(questions)) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的问答id:" + targetIds);
        }
        AppQuestionListVO question = questions.get(0);
        builder.targetTitle(question.getContent());
        builder.targetPublishedAt(DateUtil.toLocalDateTime(question.getCreatedAt()));
        builder.targetPublishedBy(0);
    }

    private void setAnswerInfo(KtsHitRecordsMsg.KtsHitRecordsMsgBuilder builder, List<Integer> targetIds) {
        List<AnswerListVO> answers = ResultUtil.feignResult(answerFeign::selectListByIds, targetIds, "批量查询答案信息");
        if (CollectionUtils.isEmpty(answers)) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的答案id:" + targetIds);
        }
        AnswerListVO answer = answers.get(0);
        builder.targetTitle(answer.getContent());
        builder.targetPublishedAt(DateUtil.toLocalDateTime(answer.getCreatedAt()));
        builder.targetPublishedBy(0);
    }

    private void setCommentInfo(KtsHitRecordsMsg.KtsHitRecordsMsgBuilder builder, Integer targetId) {
        KtsCommentsVo comments = ResultUtil.feignResult(ktsCommentFeign::getKtsCommentsById, targetId, "批量查询评论信息");
        if (comments == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的评论id:" + targetId);
        }
        builder.targetTitle(comments.getContent());
        builder.targetPublishedAt(comments.getCreatedAt());
        builder.targetPublishedBy(comments.getCreatedBy());
    }

    private void setMeditationInfo(KtsHitRecordsMsg.KtsHitRecordsMsgBuilder builder, List<Integer> targetIds) {
        List<KtsMeditationH5FeignVo> meditations = ResultUtil.feignResult(ktsMeditationFeign::getByMeditationIds, targetIds, "批量查询冥想信息");
        if (CollectionUtils.isEmpty(meditations)) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的冥想id:" + targetIds);
        }
        KtsMeditationH5FeignVo meditation = meditations.get(0);
        builder.targetTitle(meditation.getTitle());
        builder.targetPublishedAt(meditation.getCreatedAt());
        builder.targetPublishedBy(meditation.getCreatedBy());
    }

    private void setArticleInfo(KtsHitRecordsMsg.KtsHitRecordsMsgBuilder builder, List<Integer> targetIds) {
        List<KtsArticlesH5FeignVo> articles = ResultUtil.feignResult(ktsArticlesFeign::getByArticleIds, targetIds, "根据id查询文章信息");
        if (CollectionUtils.isEmpty(articles)) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的文章id:" + targetIds);
        }
        KtsArticlesH5FeignVo article = articles.get(0);
        builder.targetTitle(article.getTitle());
        builder.targetPublishedAt(article.getCreatedAt());
        builder.targetPublishedBy(article.getCreatedBy());
    }
}
