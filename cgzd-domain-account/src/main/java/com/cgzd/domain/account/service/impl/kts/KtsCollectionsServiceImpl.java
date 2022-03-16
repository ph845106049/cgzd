package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.backend.KtsCollectionsDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsFeignBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsCollectionsSearchDto;
import com.cgzd.common.account.enums.kts.TargetTypeEnum;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsFeignItemVo;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsCollectionsVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsFeignItemVo;
import com.cgzd.common.assess.pojo.vo.question.AppQuestionListVO;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.domain.account.entity.kts.KtsCollections;
import com.cgzd.domain.account.entity.kts.KtsUserDownloads;
import com.cgzd.domain.account.mapper.kts.KtsCollectionsMapper;
import com.cgzd.domain.account.service.kts.KtsCollectionsService;
import com.cgzd.domain.account.service.kts.KtsCommonMqService;
import com.cgzd.feign.assess.feign.QuestionFeign;
import com.cgzd.knowledge.KtsArticlesFeign;
import com.cgzd.knowledge.KtsMeditationFeign;
import com.cgzd.knowledge.vo.kts.KtsArticlesH5FeignVo;
import com.cgzd.knowledge.vo.kts.KtsArticlesH5Vo;
import com.cgzd.knowledge.vo.kts.KtsMeditationH5FeignVo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户收藏 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Service
@Slf4j
public class KtsCollectionsServiceImpl implements KtsCollectionsService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsCollectionsMapper ktsCollectionsMapper;

    @Resource
    private KtsCommonMqService ktsCommonMqService;

    @Resource
    private KtsArticlesFeign ktsArticlesFeign;

    @Resource
    private KtsMeditationFeign ktsMeditationFeign;
    @Resource
    private QuestionFeign questionFeign;

    @Override
    public KtsCollectionsVo getKtsCollectionsById(Integer id) {
        KtsCollections ktsCollections = ktsCollectionsMapper.selectById(id);
        return ktsCollections == null ? null : convertToVo(ktsCollections);
    }

    @Override
    public void createKtsCollections(KtsCollectionsDto dto) {
        if (TargetTypeEnum.ARTICLE.getCode().equals(dto.getTargetType()) && dto.getSourceId() == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "收藏文章时，请传入文章的宝典id");
        }
        // 查询是否收藏过
        KtsCollections collect = ktsCollectionsMapper.hasCollect(dto);
        if (collect != null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "不可以重复收藏");
        }
        // 封装实体
        KtsCollections ktsCollections = transferToInsertObj(dto);
        // 插入
        if (ktsCollectionsMapper.insertSelective(ktsCollections) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "收藏失败");
        }
        // 发送收藏消息，统计收藏数
        KtsCommonMqService.Msg msg = KtsCommonMqService.Msg.builder().method(1).targetId(dto.getTargetId())
                .targetType(dto.getTargetType()).sourceId(dto.getSourceId()).build();
        ktsCommonMqService.sendCollectMsg(msg);
        // TODO 发送点击消息，记录点击信息
    }

    @Override
    public void cancelCollect(KtsCollectionsDto dto) {
        if (TargetTypeEnum.ARTICLE.getCode().equals(dto.getTargetType()) && dto.getSourceId() == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "取消收藏文章时，请传入文章的宝典id");
        }
        // 查询是否收藏过
        KtsCollections collect = ktsCollectionsMapper.hasCollect(dto);
        if (collect == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "参数不正确");
        }
        // 删除
        if (ktsCollectionsMapper.deleteById(collect.getId()) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "取消收藏失败");
        }
        // 发送取消收藏消息，统计收藏数
        KtsCommonMqService.Msg msg = KtsCommonMqService.Msg.builder().method(2).targetId(dto.getTargetId())
                .targetType(dto.getTargetType()).sourceId(dto.getSourceId()).build();
        ktsCommonMqService.sendCollectMsg(msg);
    }

    @Override
    public Boolean checkIfCollect(KtsCollectionsDto dto) {
        if (dto.getUuid() == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "用户id不能为空");
        }
        // 查询是否收藏过
        KtsCollections collections = ktsCollectionsMapper.hasCollect(dto);
        return collections == null ? Boolean.FALSE : Boolean.TRUE;
    }

    @Override
    public List<KtsCollectionsFeignItemVo> searchUserCollect(KtsCollectionsFeignBatchDto dto) {
        List<KtsCollections> result = ktsCollectionsMapper.hasCollectBatch(dto);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result.stream().map(s -> {
            KtsCollectionsFeignItemVo vo = new KtsCollectionsFeignItemVo();
            BeanUtils.copyProperties(s, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public PageInfo<KtsCollectionsItemVo> myCollection(KtsCollectionsSearchDto dto) {
        PageHelper.startPage(dto.getPageNum(), dto.getPageSize(), dto.getOrderBy());
        List<KtsCollections> result = ktsCollectionsMapper.selectList(dto);
        if (CollectionUtils.isEmpty(result)) {
            return new PageInfo<>(Collections.emptyList());
        }
        List<KtsCollectionsItemVo> vos = null;
        if (TargetTypeEnum.ARTICLE.getCode().equals(dto.getTargetType())) {
            vos = convertToArticleVo(result);
        }
        if (TargetTypeEnum.MEDITATION.getCode().equals(dto.getTargetType())) {
            vos = convertToMeditationVo(result);
        }
        if (TargetTypeEnum.QUESTION.getCode().equals(dto.getTargetType())) {
            vos = convertToQuestionVo(result);
        }
        if (vos == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的收藏类型");
        }
        PageInfo<KtsCollectionsItemVo> page = new PageInfo<>(vos);
        BeanUtils.copyProperties(result, page, "list");
        return page;
    }

    private List<KtsCollectionsItemVo> convertToArticleVo(List<KtsCollections> result) {
        List<Integer> ids = result.stream().map(KtsCollections::getTargetId).collect(Collectors.toList());
        List<KtsArticlesH5FeignVo> articles = ResultUtil.feignResult(ktsArticlesFeign::getByArticleIds, ids, "批量查询文章信息");
        if (CollectionUtils.isEmpty(articles)) {
            articles = Collections.emptyList();
        }
        Map<Integer, KtsArticlesH5FeignVo> articleMap = articles.stream().collect(Collectors.toMap(KtsArticlesH5FeignVo::getId, s -> s));
        return result.stream().map(s -> {
            KtsCollectionsItemVo vo = new KtsCollectionsItemVo();
            vo.setId(s.getTargetId());
            vo.setTargetType(s.getTargetType());
            vo.setSourceId(s.getOtherId());
            vo.setArticles(articleMap.get(s.getTargetId()));
            return vo;
        }).collect(Collectors.toList());
    }

    private List<KtsCollectionsItemVo> convertToMeditationVo(List<KtsCollections> result) {
        List<Integer> ids = result.stream().map(KtsCollections::getTargetId).collect(Collectors.toList());
        List<KtsMeditationH5FeignVo> meditations = ResultUtil.feignResult(ktsMeditationFeign::getByMeditationIds, ids, "批量查询冥想信息");
        if (CollectionUtils.isEmpty(meditations)) {
            meditations = Collections.emptyList();
        }
        Map<Integer, KtsMeditationH5FeignVo> meditationMap = meditations.stream().collect(Collectors.toMap(KtsMeditationH5FeignVo::getId, s -> s));
       return result.stream().map(s -> {
            KtsCollectionsItemVo vo = new KtsCollectionsItemVo();
            vo.setId(s.getTargetId());
            vo.setTargetType(s.getTargetType());
            vo.setMeditation(meditationMap.get(s.getTargetId()));
            return vo;
        }).collect(Collectors.toList());
    }

    private List<KtsCollectionsItemVo> convertToQuestionVo(List<KtsCollections> result) {
        List<Integer> ids = result.stream().map(KtsCollections::getTargetId).collect(Collectors.toList());
        List<AppQuestionListVO> questions = ResultUtil.feignResult(questionFeign::selectListByIds, ids, "批量查询问题信息");
        if (CollectionUtils.isEmpty(questions)) {
            questions = Collections.emptyList();
        }
        Map<Integer, AppQuestionListVO> questionMap = questions.stream().collect(Collectors.toMap(AppQuestionListVO::getId, s -> s));
       return result.stream().map(s -> {
            KtsCollectionsItemVo vo = new KtsCollectionsItemVo();
            vo.setId(s.getTargetId());
            vo.setTargetType(s.getTargetType());
            vo.setQuestion(questionMap.get(s.getTargetId()));
            return vo;
        }).collect(Collectors.toList());
    }

    private KtsCollectionsVo convertToVo(KtsCollections ktsCollections) {
        KtsCollectionsVo vo = new KtsCollectionsVo();
        BeanUtils.copyProperties(ktsCollections, vo);
        return vo;
    }

    private KtsCollections transferToInsertObj(KtsCollectionsDto dto) {
        KtsCollections ktsCollections = new KtsCollections();
        BeanUtils.copyProperties(dto, ktsCollections);
        LocalDateTime now = LocalDateTime.now();
        ktsCollections.setCreatedAt(now);
        ktsCollections.setUpdatedAt(now);
        return ktsCollections;
    }
}
