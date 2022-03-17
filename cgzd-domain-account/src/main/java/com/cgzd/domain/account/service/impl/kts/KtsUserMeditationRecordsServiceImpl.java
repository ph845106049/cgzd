package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserMeditationRecordsDto;
import com.cgzd.common.account.enums.kts.TargetTypeEnum;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsSumVo;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsVo;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.domain.account.entity.kts.KtsCollections;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserMeditationRecords;
import com.cgzd.domain.account.mapper.kts.KtsUserMeditationRecordsMapper;
import com.cgzd.domain.account.service.kts.KtsUserMeditationRecordsService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.knowledge.KtsMeditationFeign;
import com.cgzd.knowledge.vo.kts.KtsMeditationH5FeignVo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
@Service
@Slf4j
public class KtsUserMeditationRecordsServiceImpl implements KtsUserMeditationRecordsService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsUserMeditationRecordsMapper ktsUserMeditationRecordsMapper;
    @Resource
    private KtsMeditationFeign ktsMeditationFeign;
    @Resource
    private KtsUserDataService userDataService;

    @Value("${userdata.defaultAvatar}")
    private String defaultAvatar;

    @Override
    public KtsUserMeditationRecordsVo getKtsUserMeditationRecordsById(Integer id) {
        KtsUserMeditationRecords ktsUserMeditationRecords = ktsUserMeditationRecordsMapper.selectById(id);
        return ktsUserMeditationRecords == null ? null : convertToVo(ktsUserMeditationRecords);
    }

    @Override
    public PageInfo<KtsUserMeditationRecordsItemVo> myRecords(KtsUserMeditationRecordsDto dto) {
        PageHelper.startPage(dto.getPageNum(), dto.getPageSize(), dto.getOrderBy());
        List<KtsUserMeditationRecords> result = ktsUserMeditationRecordsMapper.selectList(dto);
        if (CollectionUtils.isEmpty(result)) {
            return new PageInfo<>(Collections.emptyList());
        }
        // 获取冥想明细
        Map<Integer, KtsMeditationH5FeignVo> meditationMap = getMeditationMap(result);
        // 封装结果
        List<KtsUserMeditationRecordsItemVo> vos = result.stream().map(s -> {
            KtsUserMeditationRecordsItemVo vo = new KtsUserMeditationRecordsItemVo();
            BeanUtils.copyProperties(s, vo);
            Optional.ofNullable(meditationMap.get(s.getTargetId())).ifPresent(m -> {
                vo.setTitle(m.getTitle());
                vo.setCover(m.getCover());
                vo.setHits(m.getHits());
                vo.setDuration(m.getDuration());
                vo.setIdDelete(m.getIsDel());
            });
            vo.setDateTime(s.getUpdatedAt().toLocalDate());
            vo.setHoursTime(s.getUpdatedAt().toLocalTime());
            return vo;
        }).collect(Collectors.toList());
        PageInfo<KtsUserMeditationRecordsItemVo> page = new PageInfo<>(vos);
        BeanUtils.copyProperties(result, page, "list");
        return page;
    }

    @Override
    public void updateListenTime(Integer uuid, Integer listenTimeLong, Integer id) {
        // 校验
        KtsUserMeditationRecords records = checkIfExists(uuid, id);
        // 封装
        KtsUserMeditationRecords update = new KtsUserMeditationRecords();
        update.setId(records.getId());
        update.setListenTime(records.getListenTime() + listenTimeLong);
        if (ktsUserMeditationRecordsMapper.updateById(update) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"更新用户播放时长失败");
        }
    }

    @Override
    public void delete(Integer uuid, Integer id) {
        // 校验
        KtsUserMeditationRecords records = checkIfExists(uuid, id);
        if (ktsUserMeditationRecordsMapper.deleteById(records.getId()) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"删除用户播放记录失败");
        }
    }

    @Override
    public KtsUserMeditationRecordsSumVo sum(Integer uuid) {
        // 统计用户播放数量
        Integer count = ktsUserMeditationRecordsMapper.count(uuid, TargetTypeEnum.MEDITATION.getCode());
        // 统计用户播放总时长
        Integer sum = ktsUserMeditationRecordsMapper.sumListenTime(uuid, TargetTypeEnum.MEDITATION.getCode());
        sum = sum == null ? 0 : sum;
        // 查询用户信息
        KtsUserData user = userDataService.getUserDataByUuid(uuid);
        if (user == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"用户不存在");
        }
        KtsUserMeditationRecordsSumVo vo = new KtsUserMeditationRecordsSumVo();
        String avatar = StringUtils.isEmpty(user.getAvatar()) ? defaultAvatar : user.getAvatar();
        vo.setUuid(uuid).setRealName(user.getRealname()).setAvatar(avatar).setNum(count).setLongTime(sum);
        return vo;
    }

    private KtsUserMeditationRecords checkIfExists(Integer uuid, Integer id) {
        KtsUserMeditationRecords records = ktsUserMeditationRecordsMapper.selectByUserIdAndTargetId(uuid, id,
                TargetTypeEnum.MEDITATION.getCode());
        if (records == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"参数不正确！");
        }
        return records;
    }

    private Map<Integer, KtsMeditationH5FeignVo> getMeditationMap(List<KtsUserMeditationRecords> result) {
        List<Integer> ids = result.stream().map(KtsUserMeditationRecords::getTargetId).collect(Collectors.toList());
        List<KtsMeditationH5FeignVo> meditations = ResultUtil.feignResult(ktsMeditationFeign::getByMeditationIds, ids, "批量查询冥想信息");
        if (CollectionUtils.isEmpty(meditations)) {
            meditations = Collections.emptyList();
        }
        return meditations.stream().collect(Collectors.toMap(KtsMeditationH5FeignVo::getId, s -> s));
    }

    private KtsUserMeditationRecordsVo convertToVo(KtsUserMeditationRecords ktsUserMeditationRecords) {
        KtsUserMeditationRecordsVo vo = new KtsUserMeditationRecordsVo();
        BeanUtils.copyProperties(ktsUserMeditationRecords, vo);
        return vo;
    }


}
