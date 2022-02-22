package com.cgzd.domain.account.service.impl;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.SysUserAgentChangePasswordDto;
import com.cgzd.common.account.dto.SysUserAgentDto;
import com.cgzd.common.account.vo.SysUserAgentItemVo;
import com.cgzd.common.account.vo.SysUserAgentVo;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.constant.redis.RedisConstant;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.RedisService;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.common.util.ruoyi.RuoYiSecurityUtils;
import com.cgzd.domain.account.mapper.SysUserAgentMapper;
import com.cgzd.domain.account.entity.SysUserAgent;
import com.cgzd.domain.account.service.CommonMqService;
import com.cgzd.domain.account.service.SysUserAgentService;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.message.dto.sms.SmsCodeDTO;

import com.cgzd.message.feign.MessageFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * 代理商用户 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
@Service
@Slf4j
public class SysUserAgentServiceImpl implements SysUserAgentService {

    /**
     * 修改密码时的redis验证码key
     */
    private static final String REDIS_CHANGE_PASSWORD_CODE = "cgzd:agent:changePassword:code:";

    /**
     * 密码校验正则（必须含有数字和字母）
     */
    private static final Pattern p = Pattern.compile("^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]+$");
    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private SysUserAgentMapper sysUserAgentMapper;

    @Resource
    private MessageFeign messageFeign;

    @Resource
    private RedisService redisUtil;

    @Resource
    private CommonMqService commonMqService;
    @Resource
    private UniqueService uniqueService;
    @Override
    public SysUserAgentVo getSysUserAgentById(Long id) {
        SysUserAgent sysUserAgent = sysUserAgentMapper.selectById(id);
        return sysUserAgent == null ? null : convertToVo(sysUserAgent);
    }

    @Override
    public void createSysUserAgent(SysUserAgentDto dto) {
        // 如果已有用户，忽略此请求
        SysUserAgent agent = sysUserAgentMapper.selectByAccount(dto.getAccount());
        if (agent != null) {
            return;
        }
        // 封装实体
        SysUserAgent sysUserAgent = transferToInsertObj(dto);
        // 插入
        if (sysUserAgentMapper.insertSelective(sysUserAgent) <= ROWS_ZERO) {
            throw new CgzdBaseException("CodeConsEnum.XXX");
        }
        // 开通用户 - 发送系统开通消息
        commonMqService.sendOpenPermissionMsg(sysUserAgent.getUserId());
    }

    @Override
    public void updateSysUserAgent(SysUserAgentDto dto) {
        // 校验是否存在
        checkIfExists(dto.getUserId());
        // 封装实体
        SysUserAgent sysUserAgent = transferToUpdateObj(dto);
        // 更新 ---> 失败，抛出异常
        if (sysUserAgentMapper.updateById(sysUserAgent) <= ROWS_ZERO) {
            throw new CgzdBaseException("CodeConsEnum.XXX");
        }
    }

    @Override
    public void deleteSysUserAgentById(Long id) {
        // 校验是否存在
        checkIfExists(id);
        // 封装实体 TODO 用户
        SysUserAgent sysUserAgent = SysUserAgent.builder().userId(id).isDel(Boolean.TRUE).updateUser(1L)
                .updateTime(LocalDateTime.now()).build();
        // 逻辑删除班型  ---> 失败抛出异常
        if (sysUserAgentMapper.updateById(sysUserAgent) <= ROWS_ZERO) {
            throw new CgzdBaseException("CodeConsEnum.XXX");
        }
    }

    @Override
    public SysUserAgentVo getByAccount(String account) {
        SysUserAgent sysUserAgent = sysUserAgentMapper.selectByAccount(account);
        return sysUserAgent == null ? null : convertToVo(sysUserAgent);
    }

    @Override
    public void sendValidCode(String phone) {
        // 简单校验手机号格式
        if (!phone.matches("^[1]\\d{10}$")) {
            throw new CgzdBaseException(CodeConsEnum.PHONE_NUM_FORMAT_ERROR);
        }
        // 生成验证码
        String code = generateCode(6);
        // 调用消息平台发送验证码
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setPhone(phone);
        smsCodeDTO.setCode(code);
        BaseResponse response = messageFeign.code(smsCodeDTO);
        if (Objects.nonNull(response) && response.getCode() == CodeCons.SUCCESS_CODE) {
            // 验证码写入redis
            String key = String.format("%s%s", REDIS_CHANGE_PASSWORD_CODE, phone);
            redisUtil.setCacheObject(key, code, RedisConstant.LOGIN_CODE_KEY_EXPIRED_TIME, TimeUnit.SECONDS);
            log.info("change password, phone = {}, valid code {}", phone, code);
            return;
        }
        throw new CgzdBaseException(CodeConsEnum.SEND_CODE_ERROR);
    }

    @Override
    public void changePassword(SysUserAgentChangePasswordDto dto) {
        checkPassword(dto.getPassword());
        checkPassword(dto.getPassword2());
        if (!dto.getPassword().equals(dto.getPassword2())) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "两次输入的密码不一致");
        }
        // 获取缓存中的验证码并校验和客户端传递的是否一致
        String verificationCode = redisUtil.getSpliceKeyCache(REDIS_CHANGE_PASSWORD_CODE, dto.getPhone());
        if (StringUtils.isEmpty(verificationCode) || !verificationCode.equals(dto.getCheckCode())) {
            throw new CgzdBaseException(CodeConsEnum.CHECK_CODE_ERROR);
        }
        SysUserAgent agent = sysUserAgentMapper.selectByAccount(dto.getPhone());
        if (agent == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "手机号码不是系统中的账户，请检查");
        }
        // 加密
        String encrypt = RuoYiSecurityUtils.encryptPassword(dto.getPassword());
        SysUserAgent.SysUserAgentBuilder builder = SysUserAgent.builder().userId(agent.getUserId()).password(encrypt)
                .updateUser(1L).updateTime(LocalDateTime.now());
        // 改为已修改密码
        if (Objects.equals(agent.getIfChangePassword(), Boolean.FALSE)) {
            builder.ifChangePassword(Boolean.TRUE);
        }
        SysUserAgent sysUserAgent = builder.build();
        // 更新 ---> 失败，抛出异常
        if (sysUserAgentMapper.updateById(sysUserAgent) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "更新代理商用户密码失败");
        }
    }

    @Override
    public SysUserAgentVo getCurrentUserInfo() {
        Long userId = RequestInfoUtil.getUserId();
        if (userId == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "当前用户未登录, 请重新登陆");
        }
        SysUserAgent sysUserAgent = sysUserAgentMapper.selectById(userId);
        return sysUserAgent == null ? null : convertToVo(sysUserAgent);
    }

    @Override
    public List<SysUserDictVo> getAgentUserDicts(String name) {
        List<SysUserDictVo> result = sysUserAgentMapper.selectAllAgentUserDicts(name);
        return CollectionUtils.isEmpty(result) ? Collections.emptyList() : result;
    }

    @Override
    public List<SysUserDictVo> getUserNames(List<Long> agentUserIds) {
        if (CollectionUtils.isEmpty(agentUserIds)) {
            return Collections.emptyList();
        }
        List<SysUserDictVo> result = sysUserAgentMapper.selectUserNameByUserIds(agentUserIds);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result;
    }

    private void checkPassword(String password) {
        if (password.length() < 6 || password.length() > 16) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "密码长度必须为6~16位");
        }
        Matcher matcher = p.matcher(password);
        if (!matcher.matches()) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "密码必须同时包含数字和字母");
        }
    }

    /**
     * 根据指定位数生成验证码
     *
     * @param j
     * @return
     */
    public String generateCode(int j) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < j; i++) {
            sb.append((int) (Math.random() * 9));
        }

        return sb.toString();
    }

    private SysUserAgentVo convertToVo(SysUserAgent sysUserAgent) {
        SysUserAgentVo vo = new SysUserAgentVo();
        BeanUtils.copyProperties(sysUserAgent, vo);
        return vo;
    }

    private void checkIfExists(Long id) {
        if (sysUserAgentMapper.count(id) <= ROWS_ZERO) {
            log.warn("find no sys_user_agent by id, id = {}", id);
            throw new CgzdBaseException("CodeConsEnum.XXX");
        }
    }

    private SysUserAgent transferToInsertObj(SysUserAgentDto dto) {
        SysUserAgent sysUserAgent = new SysUserAgent();
        BeanUtils.copyProperties(dto, sysUserAgent);
        LocalDateTime now = LocalDateTime.now();
        sysUserAgent.setUserId(uniqueService.getSnowKey());
        sysUserAgent.setStatus(Boolean.TRUE);
        sysUserAgent.setIsDel(Boolean.FALSE);
        sysUserAgent.setCreateUser(RequestInfoUtil.getUserIdOrDefault());
        sysUserAgent.setCreateTime(now);
        sysUserAgent.setUpdateUser(RequestInfoUtil.getUserIdOrDefault());
        sysUserAgent.setUpdateTime(now);
        return sysUserAgent;
    }

    private SysUserAgent transferToUpdateObj(SysUserAgentDto dto) {
        SysUserAgent sysUserAgent = new SysUserAgent();
        BeanUtils.copyProperties(dto, sysUserAgent);
        LocalDateTime now = LocalDateTime.now();
        sysUserAgent.setUpdateUser(RequestInfoUtil.getUserIdOrDefault());
        sysUserAgent.setUpdateTime(now);
        return sysUserAgent;
    }

}
