package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.domain.account.entity.kts.KtsUserDownloads;
import com.cgzd.domain.account.mapper.kts.KtsUserDownloadsMapper;
import com.cgzd.domain.account.service.kts.KtsUserDownloadsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户下载 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Service
@Slf4j
public class KtsUserDownloadsServiceImpl implements KtsUserDownloadsService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsUserDownloadsMapper ktsUserDownloadsMapper;

    @Override
    public KtsUserDownloadsVo getKtsUserDownloadsById(Integer id) {
        KtsUserDownloads ktsUserDownloads = ktsUserDownloadsMapper.selectById(id);
        return ktsUserDownloads == null ? null : convertToVo(ktsUserDownloads);
    }

    @Override
    public void createKtsUserDownloads(KtsUserDownloadsDto dto) {
        // 封装实体
        KtsUserDownloads ktsUserDownloads = transferToInsertObj(dto);
        // 插入
        if (ktsUserDownloadsMapper.insertSelective(ktsUserDownloads) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    @Override
    public void updateKtsUserDownloads(KtsUserDownloadsDto dto) {
        // 校验是否存在
        checkIfExists(dto.getId());
        // 封装实体
        KtsUserDownloads ktsUserDownloads = transferToUpdateObj(dto);
        // 更新 ---> 失败，抛出异常
        if (ktsUserDownloadsMapper.updateById(ktsUserDownloads) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    @Override
    public void deleteKtsUserDownloadsById(Integer id) {
        // 校验是否存在
        checkIfExists(id);
        // 封装实体 TODO 用户
        KtsUserDownloads ktsUserDownloads = KtsUserDownloads.builder().id(id).build();
        // 逻辑删除  ---> 失败抛出异常
        if (ktsUserDownloadsMapper.updateById(ktsUserDownloads) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    private KtsUserDownloadsVo convertToVo(KtsUserDownloads ktsUserDownloads) {
        KtsUserDownloadsVo vo = new KtsUserDownloadsVo();
        BeanUtils.copyProperties(ktsUserDownloads, vo);
        return vo;
    }

    private void checkIfExists(Integer id) {
        if (ktsUserDownloadsMapper.count(id) <= ROWS_ZERO) {
            log.warn("find no kts_user_downloads by id, id = {}", id);
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"");
        }
    }

    private KtsUserDownloads transferToInsertObj(KtsUserDownloadsDto dto) {
        KtsUserDownloads ktsUserDownloads = new KtsUserDownloads();
        BeanUtils.copyProperties(dto, ktsUserDownloads);
        LocalDateTime now = LocalDateTime.now();
        return ktsUserDownloads;
    }

    private KtsUserDownloads transferToUpdateObj(KtsUserDownloadsDto dto) {
        KtsUserDownloads ktsUserDownloads = new KtsUserDownloads();
        BeanUtils.copyProperties(dto, ktsUserDownloads);
        LocalDateTime now = LocalDateTime.now();
        return ktsUserDownloads;
    }

}
