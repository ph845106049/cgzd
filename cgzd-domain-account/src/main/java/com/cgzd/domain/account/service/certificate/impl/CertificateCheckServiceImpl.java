package com.cgzd.domain.account.service.certificate.impl;

import com.alibaba.fastjson.JSON;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.certificate.CertificateCheckCheckDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckInsertDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckQueryDTO;
import com.cgzd.common.account.vo.certificate.CertificateCheckInfoVO;
import com.cgzd.common.account.vo.certificate.CertificateCheckVO;
import com.cgzd.common.base.header.BaseHeader;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.SensitiveInfoUtil;
import com.cgzd.domain.account.entity.AppUserInfo;
import com.cgzd.domain.account.entity.certificate.CertificateCheckDO;
import com.cgzd.domain.account.entity.certificate.CertificateCheckMsgDO;
import com.cgzd.domain.account.mapper.primary.AppUserInfoMapper;
import com.cgzd.domain.account.mapper.primary.certificate.ICertificateCheckMapper;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.domain.account.service.certificate.ICertificateCheckService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cglib.beans.BeanCopier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author : fht
 * @date : 2021/12/16 14:32
 * @description : 结业证书审核 - CertificateCheckServiceImpl
 */
@Slf4j
@Service
public class CertificateCheckServiceImpl extends BaseHeader implements ICertificateCheckService {

    @Autowired
    private ICertificateCheckMapper certificateCheckMapper;

    @Autowired
    private AppUserInfoMapper appUserInfoMapper;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Value("${topic.addMessageTopic}")
    private String addMessageTopic;

    /**
     * 临时ID初始值
     */
    private static final Long ID_INIT_TEMP = 0L;

    /**
     * 操作行数 - 0
     */
    private static final Integer ROWS_ZERO = 0;
    @Resource
    private UniqueService uniqueService;

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public BaseResponse insert(CertificateCheckInsertDTO dto) {
        //当前登录人ID
        String headerUserId = getHeaderUserId();
        if (StringUtils.isBlank(headerUserId)) {
            throw new CgzdBaseException(CodeConsEnum.USER_ID_NOT_EXIST);
        }
        //DTO - DO
        CertificateCheckDO certificateCheckDO = convertDTO(dto);
        //ID
        certificateCheckDO.setId(uniqueService.getSnowKey());
        certificateCheckDO.setAppUserId(Long.valueOf(headerUserId));
        certificateCheckDO.setCreateUser(Long.valueOf(headerUserId));
        certificateCheckDO.setUpdateUser(Long.valueOf(headerUserId));
        //根据用户ID查询
        CertificateCheckDO oldDO = certificateCheckMapper.selectByUserId(certificateCheckDO.getAppUserId());
        if (Objects.isNull(oldDO)) {
            //新增插入
            Integer insert = certificateCheckMapper.insert(certificateCheckDO);
            if (insert > ROWS_ZERO) {
                log.info("CertificateCheckServiceImpl insert - DO : {}", JSON.toJSONString(certificateCheckDO));
                return BaseResponse.success();
            }
        } else {
            //更新修改 - 修改审核信息并且改为待审核
            certificateCheckDO.setId(oldDO.getId());
            certificateCheckDO.setStatus(1);
            //更新修改
            Integer update = certificateCheckMapper.update(certificateCheckDO);
            if (update > ROWS_ZERO) {
                log.info("CertificateCheckServiceImpl update - DO : {}", JSON.toJSONString(certificateCheckDO));
                return BaseResponse.success();
            }
        }
        return BaseResponse.error(CodeConsEnum.CERTIFICATE_CHECK_OPERATION_FAIL.getCode(), CodeConsEnum.CERTIFICATE_CHECK_OPERATION_FAIL.getMsg());
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public BaseResponse check(CertificateCheckCheckDTO dto) {
        //当前登录人ID
        String headerUserId = getHeaderUserId();
        if (StringUtils.isBlank(headerUserId)) {
            throw new CgzdBaseException(CodeConsEnum.USER_ID_NOT_EXIST);
        }
        //根据ID查询
        CertificateCheckDO oldDO = certificateCheckMapper.selectById(dto.getId());
        //ID - 不存在
        if (Objects.isNull(oldDO)) {
            return BaseResponse.error(CodeConsEnum.CERTIFICATE_CHECK_NOT_EXIST.getCode(), CodeConsEnum.CERTIFICATE_CHECK_NOT_EXIST.getMsg());
        }
        //DTO - DO
        CertificateCheckDO updateDO = new CertificateCheckDO();
        updateDO.setId(dto.getId());
        updateDO.setStatus(dto.getStatus());
        updateDO.setRemark(dto.getRemark());
        updateDO.setUpdateUser(Long.valueOf(headerUserId));
        //更新修改
        Integer update = certificateCheckMapper.update(updateDO);
        if (update > ROWS_ZERO) {
            log.info("CertificateCheckServiceImpl check - DO : {}", JSON.toJSONString(updateDO));
            //发送消息
            sendMsg(oldDO, dto.getStatus());
            return BaseResponse.success();
        }
        return BaseResponse.error(CodeConsEnum.CERTIFICATE_CHECK_OPERATION_FAIL.getCode(), CodeConsEnum.CERTIFICATE_CHECK_OPERATION_FAIL.getMsg());
    }

    @Override
    public BaseResponse<CertificateCheckInfoVO> selectById(Long id) {
        //InfoVO
        CertificateCheckInfoVO infoVO = null;
        //根据ID查询
        CertificateCheckDO oldDO = certificateCheckMapper.selectById(id);
        if (Objects.nonNull(oldDO)) {
            //DO-InfoVO
            infoVO = convertInfoVO(oldDO);
        }
        return BaseResponse.success(infoVO);
    }

    @Override
    public BaseResponse<String> phone(Long id) {
        StringBuffer sb = new StringBuffer();
        //根据ID查询
        CertificateCheckDO oldDO = certificateCheckMapper.selectById(id);
        if (Objects.nonNull(oldDO)) {
            //手机号
            CertificateCheckInfoVO infoVO = convertInfoVO(oldDO);
            sb.append(infoVO.getPhone());
        }
        return BaseResponse.success(sb.toString());
    }

    @Override
    public BaseResponse<CertificateCheckInfoVO> selectByUserId(Long userId) {
        //InfoVO
        CertificateCheckInfoVO infoVO = null;
        //根据用户ID查询
        CertificateCheckDO oldDO = certificateCheckMapper.selectByUserId(userId);
        if (Objects.nonNull(oldDO)) {
            //DO-InfoVO
            infoVO = convertInfoVO(oldDO);
        }
        return BaseResponse.success(infoVO);
    }

    @Override
    public BaseResponse<PageInfo<CertificateCheckVO>> pageList(CertificateCheckQueryDTO queryDTO) {
        //分页查询
        PageInfo pageInfo = PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize())
                .doSelectPageInfo(() -> certificateCheckMapper.selectPageList(queryDTO));
        //DO - VO
        List<CertificateCheckDO> list = pageInfo.getList();
        List<CertificateCheckVO> vos = new ArrayList<>();
        list.stream().forEach(
                courseDO -> {
                    CertificateCheckVO vo = convertVO(courseDO);
                    vos.add(vo);
                }
        );
        //处理手机号
        if (!CollectionUtils.isEmpty(vos)) {
            processPhone(vos);
        }
        pageInfo.setList(vos);
        return BaseResponse.success(pageInfo);
    }

    /**
     * 转换DTO
     *
     * @param dto
     * @return
     */
    private CertificateCheckDO convertDTO(CertificateCheckInsertDTO dto) {
        //DTO - DO
        CertificateCheckDO certificateCheckDO = new CertificateCheckDO();
        BeanCopier copier = BeanCopier.create(CertificateCheckInsertDTO.class, CertificateCheckDO.class, false);
        copier.copy(dto, certificateCheckDO, null);
        return certificateCheckDO;
    }

    /**
     * 转换VO
     *
     * @param certificateCheckDO
     * @return
     */
    private CertificateCheckVO convertVO(CertificateCheckDO certificateCheckDO) {
        //DO - VO
        CertificateCheckVO vo = new CertificateCheckVO();
        BeanCopier copier = BeanCopier.create(CertificateCheckDO.class, CertificateCheckVO.class, false);
        copier.copy(certificateCheckDO, vo, null);
        vo.setId(String.valueOf(certificateCheckDO.getId()));
        vo.setAppUserId(String.valueOf(certificateCheckDO.getAppUserId()));
        return vo;
    }

    /**
     * 转换infoVO
     *
     * @param certificateCheckDO
     * @return
     */
    private CertificateCheckInfoVO convertInfoVO(CertificateCheckDO certificateCheckDO) {
        //DO - InfoVO
        CertificateCheckInfoVO infoVO = new CertificateCheckInfoVO();
        BeanCopier copier = BeanCopier.create(CertificateCheckDO.class, CertificateCheckInfoVO.class, false);
        copier.copy(certificateCheckDO, infoVO, null);
        infoVO.setId(String.valueOf(certificateCheckDO.getId()));
        infoVO.setAppUserId(String.valueOf(certificateCheckDO.getAppUserId()));
        //用户ID集
        List<Long> userIds = new ArrayList<>();
        userIds.add(Long.valueOf(certificateCheckDO.getAppUserId()));
        //根据用户ID集查询用户列表
        List<AppUserInfo> userList = appUserInfoMapper.findAppUserInfoByUserIdList(userIds);
        //遍历设置创建人名称 - 过滤对应用户
        AppUserInfo appUserInfo = userList.stream().filter(temp -> temp.getUserId().equals(certificateCheckDO.getAppUserId())).findFirst().orElse(null);
        if (Objects.nonNull(appUserInfo)) {
            //手机号
            infoVO.setPhone(appUserInfo.getPhoneNumber());
        }
        return infoVO;
    }

    /**
     * 处理手机号
     *
     * @param list
     */
    private void processPhone(List<CertificateCheckVO> list) {
        //用户ID集
        List<Long> userIds = new ArrayList<>();
        list.forEach(vo ->
                userIds.add(Long.valueOf(vo.getAppUserId()))
        );
        //根据用户ID集查询用户列表
        List<AppUserInfo> userList = appUserInfoMapper.findAppUserInfoByUserIdList(userIds);
        //遍历设置创建人名称
        list.forEach(vo -> {
            //过滤对应用户
            AppUserInfo appUserInfo = userList.stream().filter(temp -> temp.getUserId().equals(Long.valueOf(vo.getAppUserId()))).findFirst().orElse(null);
            if (Objects.nonNull(appUserInfo)) {
                // 手机号码脱敏处理
                String hidePhone = SensitiveInfoUtil.mobilePhone(appUserInfo.getPhoneNumber());
                vo.setPhone(hidePhone);
            }
        });
    }

    /**
     * 发送消息
     *
     * @param checkDO
     */
    private void sendMsg(CertificateCheckDO checkDO, Integer checkStatus) {
        //默认 - 不通过
        Integer type = 4;
        //审核通过
        if (checkStatus.equals(3)) {
            //通过
            type = 3;
        }
        //消息DO
        CertificateCheckMsgDO msgDO = CertificateCheckMsgDO.builder()
                .type(type)
                .userId(checkDO.getAppUserId())
                .userType(1)
                .userName(checkDO.getFullName())
                .build();
        //发送消息
        rocketMQTemplate.convertAndSend(addMessageTopic, JSON.toJSONString(msgDO));
        log.info("CertificateCheckServiceImpl check sendMsg  - topic : {} , msgDO : {}", addMessageTopic, msgDO);
    }

}
