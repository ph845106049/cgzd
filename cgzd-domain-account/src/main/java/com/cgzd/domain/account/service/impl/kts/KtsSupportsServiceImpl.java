package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.backend.KtsSupportsDto;
import com.cgzd.common.account.dto.kts.backend.KtsSupportsFeignBatchDto;
import com.cgzd.common.account.enums.kts.TargetTypeEnum;
import com.cgzd.common.account.vo.kts.user.KtsSupportsFeignItemVo;
import com.cgzd.common.account.vo.kts.user.KtsSupportsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.domain.account.entity.kts.KtsSupports;
import com.cgzd.domain.account.mapper.kts.KtsSupportsMapper;
import com.cgzd.domain.account.service.kts.KtsCommonMqService;
import com.cgzd.domain.account.service.kts.KtsSupportsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户点赞 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Service
@Slf4j
public class KtsSupportsServiceImpl implements KtsSupportsService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsSupportsMapper ktsSupportsMapper;

    @Resource
    private KtsCommonMqService ktsCommonMqService;

    @Override
    public KtsSupportsVo getKtsSupportsById(Integer id) {
        KtsSupports ktsSupports = ktsSupportsMapper.selectById(id);
        return ktsSupports == null ? null : convertToVo(ktsSupports);
    }

    @Override
    public void createKtsSupports(KtsSupportsDto dto) {
        if (TargetTypeEnum.ARTICLE.getCode().equals(dto.getTargetType()) && dto.getSourceId() == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "点赞文章时，请传入文章的宝典id");
        }
        // 查询是否点赞过
        KtsSupports support = ktsSupportsMapper.hasSupport(dto);
        if (support != null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "不可以重复点赞");
        }
        // 封装实体
        KtsSupports ktsSupports = transferToInsertObj(dto);
        // 插入点赞
        if (ktsSupportsMapper.insertSelective(ktsSupports) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "点赞失败");
        }
        // 发送点赞消息，统计点赞数
        KtsCommonMqService.Msg msg = KtsCommonMqService.Msg.builder().method(1).targetId(dto.getTargetId())
                .targetType(dto.getTargetType()).sourceId(dto.getSourceId()).build();
        ktsCommonMqService.sendSupportMsg(msg);
        // 发送点击消息，记录点击信息
        ktsCommonMqService.sendSupportHitMsg(ktsSupports.getId());
    }

    @Override
    public void cancelSupport(KtsSupportsDto dto) {
        if (TargetTypeEnum.ARTICLE.getCode().equals(dto.getTargetType()) && dto.getSourceId() == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "取消点赞文章时，请传入文章的宝典id");
        }
        // 查询是否点赞过
        KtsSupports support = ktsSupportsMapper.hasSupport(dto);
        if (support == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "参数不正确");
        }
        // 删除点赞
        if (ktsSupportsMapper.deleteById(support.getId()) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"取消点赞失败");
        }
        // 发送取消点赞消息，统计点赞数
        KtsCommonMqService.Msg msg = KtsCommonMqService.Msg.builder().method(2).targetId(dto.getTargetId())
                .targetType(dto.getTargetType()).sourceId(dto.getSourceId()).build();
        ktsCommonMqService.sendSupportMsg(msg);
    }

    @Override
    public Boolean checkIfSupport(KtsSupportsDto dto) {
        if (dto.getUuid() == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "用户id不能为空");
        }
        // 查询是否点赞过
        KtsSupports support = ktsSupportsMapper.hasSupport(dto);
        return support == null ? Boolean.FALSE : Boolean.TRUE;
    }

    @Override
    public List<KtsSupportsFeignItemVo> searchUserSupport(KtsSupportsFeignBatchDto dto) {
        List<KtsSupports> result =  ktsSupportsMapper.hasSupportBatch(dto);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result.stream().map(s -> {
            KtsSupportsFeignItemVo vo = new KtsSupportsFeignItemVo();
            BeanUtils.copyProperties(s, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    private KtsSupportsVo convertToVo(KtsSupports ktsSupports) {
        KtsSupportsVo vo = new KtsSupportsVo();
        BeanUtils.copyProperties(ktsSupports, vo);
        return vo;
    }


    private KtsSupports transferToInsertObj(KtsSupportsDto dto) {
        KtsSupports ktsSupports = new KtsSupports();
        BeanUtils.copyProperties(dto, ktsSupports);
        LocalDateTime now = LocalDateTime.now();
        ktsSupports.setCreatedAt(now);
        ktsSupports.setUpdatedAt(now);
        return ktsSupports;
    }

}
