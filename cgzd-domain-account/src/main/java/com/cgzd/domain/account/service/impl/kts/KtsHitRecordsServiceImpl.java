package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.KtsHitRecordsDto;
import com.cgzd.common.account.vo.kts.user.KtsHitRecordsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.domain.account.entity.kts.KtsHitRecords;
import com.cgzd.domain.account.mapper.kts.KtsHitRecordsMapper;
import com.cgzd.domain.account.service.kts.KtsHitRecordsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户点击记录 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-18
 */
@Service
@Slf4j
public class KtsHitRecordsServiceImpl implements KtsHitRecordsService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsHitRecordsMapper ktsHitRecordsMapper;

    @Override
    public KtsHitRecordsVo getKtsHitRecordsById(Integer id) {
        KtsHitRecords ktsHitRecords = ktsHitRecordsMapper.selectById(id);
        return ktsHitRecords == null ? null : convertToVo(ktsHitRecords);
    }

    @Override
    public void createKtsHitRecords(KtsHitRecordsDto dto) {
        // 封装实体
        KtsHitRecords ktsHitRecords = transferToInsertObj(dto);
        // 插入
        if (ktsHitRecordsMapper.insertSelective(ktsHitRecords) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    @Override
    public void updateKtsHitRecords(KtsHitRecordsDto dto) {
        // 校验是否存在
        checkIfExists(dto.getId());
        // 封装实体
        KtsHitRecords ktsHitRecords = transferToUpdateObj(dto);
        // 更新 ---> 失败，抛出异常
        if (ktsHitRecordsMapper.updateById(ktsHitRecords) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    @Override
    public void deleteKtsHitRecordsById(Integer id) {
        // 校验是否存在
        checkIfExists(id);
        // 封装实体 TODO 用户
        KtsHitRecords ktsHitRecords = KtsHitRecords.builder().id(id).build();
        // 逻辑删除  ---> 失败抛出异常
        if (ktsHitRecordsMapper.updateById(ktsHitRecords) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    private KtsHitRecordsVo convertToVo(KtsHitRecords ktsHitRecords) {
        KtsHitRecordsVo vo = new KtsHitRecordsVo();
        BeanUtils.copyProperties(ktsHitRecords, vo);
        return vo;
    }

    private void checkIfExists(Integer id) {
        if (ktsHitRecordsMapper.count(id) <= ROWS_ZERO) {
            log.warn("find no kts_hit_records by id, id = {}", id);
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    private KtsHitRecords transferToInsertObj(KtsHitRecordsDto dto) {
        KtsHitRecords ktsHitRecords = new KtsHitRecords();
        BeanUtils.copyProperties(dto, ktsHitRecords);
        LocalDateTime now = LocalDateTime.now();
        return ktsHitRecords;
    }

    private KtsHitRecords transferToUpdateObj(KtsHitRecordsDto dto) {
        KtsHitRecords ktsHitRecords = new KtsHitRecords();
        BeanUtils.copyProperties(dto, ktsHitRecords);
        LocalDateTime now = LocalDateTime.now();
        return ktsHitRecords;
    }

}
