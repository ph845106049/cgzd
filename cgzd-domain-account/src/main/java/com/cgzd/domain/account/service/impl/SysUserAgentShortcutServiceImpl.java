package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.dto.SysUserAgentShortcutDto;
import com.cgzd.common.account.vo.SysUserAgentShortcutItemVo;
import com.cgzd.common.account.vo.SysUserAgentShortcutVo;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.entity.SysUserAgentShortcut;
import com.cgzd.domain.account.mapper.SysUserAgentShortcutMapper;
import com.cgzd.domain.account.service.SysUserAgentShortcutService;
import com.cgzd.domain.account.service.UniqueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 * 代理商用户快捷方式 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-31
 */
@Service
@Slf4j
public class SysUserAgentShortcutServiceImpl implements SysUserAgentShortcutService {
    @Resource
    private UniqueService uniqueService;
    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private SysUserAgentShortcutMapper sysUserAgentShortcutMapper;

    @Override
    public SysUserAgentShortcutVo getSysUserAgentShortcutById(Long id) {
        SysUserAgentShortcut sysUserAgentShortcut = sysUserAgentShortcutMapper.selectById(id);
        return sysUserAgentShortcut == null ? null : convertToVo(sysUserAgentShortcut);
    }

    @Override
    public void createSysUserAgentShortcut(SysUserAgentShortcutDto dto) {
        // 校验是否重复
        Long userId = RequestInfoUtil.getUserId();
        if (userId == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未获取到登陆用户，请重新登陆");
        }
        List<SysUserAgentShortcutItemVo> shortcuts = sysUserAgentShortcutMapper.selectByUserId(userId);
        Optional.ofNullable(shortcuts).flatMap(s -> s.stream().filter(a -> Objects.equals(a.getCode(), dto.getCode())).findAny())
                .ifPresent(a -> {throw new CgzdBaseException(CodeCons.ERROR_CODE, "当前快捷方式已存在，请勿重复添加");});
        // 封装实体
        SysUserAgentShortcut sysUserAgentShortcut = transferToInsertObj(dto);
        // 插入
        if (sysUserAgentShortcutMapper.insert(sysUserAgentShortcut) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"插入快捷标签失败");
        }
    }

    @Override
    public void deleteSysUserAgentShortcutById(Long id) {
        // 校验是否存在
        checkIfExists(id);
        // 封装实体
        SysUserAgentShortcut sysUserAgentShortcut = SysUserAgentShortcut.builder().id(id).isDel(Boolean.TRUE).build();
        // 逻辑删除  ---> 失败抛出异常
        if (sysUserAgentShortcutMapper.updateById(sysUserAgentShortcut) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"删除快捷标签失败");
        }
    }

    @Override
    public List<SysUserAgentShortcutItemVo> getShortcutsByCurrentUser() {
        Long userId = RequestInfoUtil.getUserId();
        if (userId == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未获取到当前登陆用户id，请重新登陆");
        }
        List<SysUserAgentShortcutItemVo> result = sysUserAgentShortcutMapper.selectByUserId(userId);
        return CollectionUtils.isEmpty(result) ? Collections.emptyList() : result;
    }

    private SysUserAgentShortcutVo convertToVo(SysUserAgentShortcut sysUserAgentShortcut) {
        SysUserAgentShortcutVo vo = new SysUserAgentShortcutVo();
        BeanUtils.copyProperties(sysUserAgentShortcut, vo);
        return vo;
    }

    private void checkIfExists(Long id) {
        if (sysUserAgentShortcutMapper.count(id) <= ROWS_ZERO) {
            log.warn("find no sys_user_agent_shortcut by id, id = {}", id);
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"快捷方式已删除，请勿重复操作");
        }
    }

    private SysUserAgentShortcut transferToInsertObj(SysUserAgentShortcutDto dto) {
        SysUserAgentShortcut sysUserAgentShortcut = new SysUserAgentShortcut();
        BeanUtils.copyProperties(dto, sysUserAgentShortcut);
        sysUserAgentShortcut.setId(uniqueService.getSnowKey());
        sysUserAgentShortcut.setUserId(RequestInfoUtil.getUserIdOrDefault());
        sysUserAgentShortcut.setIsDel(Boolean.FALSE);
        return sysUserAgentShortcut;
    }


}
