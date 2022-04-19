package com.cgzd.domain.account.service.impl;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.csp.sentinel.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.Enum.PayEnum;
import com.cgzd.common.account.dto.AppUserBaseInfoDto;
import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.dto.sysuser.SysUserSearchParamDto;
import com.cgzd.common.account.vo.*;
import com.cgzd.common.market.pojo.dto.CustomerUserRelationInsertDTO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.BeanCopierUtil;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.RedisService;
import com.cgzd.common.util.log.LogPrint;
import com.cgzd.domain.account.constants.RedisConstants;
import com.cgzd.domain.account.entity.AppUserInfo;
import com.cgzd.domain.account.entity.SysAccountBalance;
import com.cgzd.domain.account.entity.SysUserInfo;
import com.cgzd.domain.account.entity.kts.KtsOffice;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.entity.kts.org.KtsOrgUsers;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.mapper.kts.KtsOfficeMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.mapper.kts.org.KtsOrgUsersMapper;
import com.cgzd.domain.account.mapper.primary.AppUserInfoMapper;
import com.cgzd.domain.account.mapper.primary.SysUserInfoDao;
import com.cgzd.domain.account.service.*;
import com.cgzd.feign.market.feign.MarketFeign;
import com.cgzd.feign.order.feign.OrderFeign;
import com.cgzd.order.common.vo.SysOrderDetailVO;
import com.cgzd.xinli.feign.XinLIRoleFeign;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author user
 * @Version v1.0
 * @ClassName com.cgzd.account.service.impl.AccountServiceImpl
 * @Date 2021/9/17 11:03
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@Service
@RefreshScope
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AccountServiceImpl implements AccountService {

    private final SysUserInfoDao sysUserInfoDao;

    private final AppUserInfoMapper appUserInfoMapper;

    private final BeanCopierUtil convert;

    private final MarketFeign marketFeign;

    private final SysUserAgentService sysUserAgentService;

    @Resource
    private KtsUsersMapper ktsUsersMapper;

    @Resource
    private KtsUserDataMapper ktsUserDataMapper;

    private final KtsOrgUsersMapper ktsOrgUsersMapper;

    private final KtsOfficeMapper ktsOfficeMapper;

    private final XinLIRoleFeign xinLIRoleFeign;

    private final UniqueService uniqueService;

    @Autowired
    private ISysAccountBalanceService sysAccountBalanceService;

    @Autowired
    private RedisService redisUtil;

    @Autowired
    private CommonMqService commonMqService;

    @Autowired
    private OrderFeign orderFeign;
    /**
     * 默认用户头像 - 男
     */
    @Value("${avatar.default.manAvatar}")
    private String manAvatar;

    /**
     * 默认用户头像 - 女
     */
    @Value("${avatar.default.womanAvatar}")
    private String womanAvatar;

    /**
     * 默认用户头像 - 未知
     */
    @Value("${avatar.default.unKnowAvatar}")
    private String unKnowAvatar;

    private final String ZIXUNSHI = "咨询师";
    private final String CONSULTANT = "consultant";
    private final String PSYCHOLOGY_TEACHER = "心理老师";
    private final String PSYTEACHER = "psyteacher";
    private final String ZIXUNORG = "咨询机构";
    private final String SCHEDULE = "schedule";

    private final String BUREAU = "bureau";
    private final String SCHOOL = "school";



    private final String ADMIN = "role::administrator";
    private final Integer ZERO = 0;
    private final String ZEROStr = "0";
    /**
     * 查询用户信息
     *
     * @param sysUserInfoDTO
     * @return
     */
    @Override
    public SysUserInfoResultVo getSysUserInfo(SysUserInfoDto sysUserInfoDTO) {
        log.info("查询用户信息 sysUserInfoDTO={} ", JSON.toJSONString(sysUserInfoDTO));
        if (StringUtils.isNotBlank(sysUserInfoDTO.getPhoneNum())) {
            sysUserInfoDTO.setUserName(sysUserInfoDao.selectUserNameByPhone(sysUserInfoDTO.getPhoneNum()));
        }
        SysUserInfo userInfo = sysUserInfoDao.getUserInfo(sysUserInfoDTO);
        log.info("查询用户信息结果 userInfo={}", JSON.toJSONString(userInfo));
        if (userInfo == null) {
            return new SysUserInfoResultVo();
        }
        SysUserInfoResultVo vo = new SysUserInfoResultVo();
        BeanUtils.copyProperties(userInfo, vo);
        return vo;
    }

    /**
     * 添加中台用户
     *
     * @param sysUserInfo
     * @return
     */
    @Override
    public BaseResponse addUserInfo(SysUserInfo sysUserInfo) {
        if (ObjectUtil.isEmpty(sysUserInfo)) {
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), CodeConsEnum.PARAMS_CODE.getMsg());
        }
        //手机号验重
        String mobile = sysUserInfo.getPhonenumber();
        Integer count = sysUserInfoDao.getSysUserInfoByPhone(mobile);
        if (ObjectUtil.isNotEmpty(count) && count > 0) {
            return BaseResponse.error(CodeConsEnum.SYS_USER_MOBILE_EXIST.getCode(), CodeConsEnum.SYS_USER_MOBILE_EXIST.getMsg());
        }
        return BaseResponse.success(sysUserInfoDao.insertUserInfo(sysUserInfo));
    }


    /**
     * 更新中台系统 登录账号
     *
     * @param mobile    新手机号
     * @param oldMobile 旧手机号
     * @return
     */
    @Override
    public BaseResponse updateSysUserMobile(String mobile, String oldMobile) {
        //参数不合格 直接返回
        if (ObjectUtil.isEmpty(mobile) || ObjectUtil.isEmpty(oldMobile)) {
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), CodeConsEnum.PARAMS_CODE.getMsg());
        }
        //手机号验重
        Integer count = sysUserInfoDao.getSysUserInfoByPhone(mobile);
        if (ObjectUtil.isNotEmpty(count) && count > 0) {
            return BaseResponse.error(CodeConsEnum.SYS_USER_MOBILE_EXIST.getCode(), CodeConsEnum.SYS_USER_MOBILE_EXIST.getMsg());
        }
        int updateResult = sysUserInfoDao.updateSysUserMobile(mobile, oldMobile);
        return BaseResponse.success(updateResult);
    }

    @Override
    public AppUserInfoVo getAppUserInfo(AppUserInfoDto appUserInfoDTO) {
        log.info("查询用户信息 appUserInfoDTO={} ", JSON.toJSONString(appUserInfoDTO));
        AppUserInfo userInfo = appUserInfoMapper.getUserInfo(appUserInfoDTO);
        AppUserInfoVo appUserInfoVO = new AppUserInfoVo();
        if (Objects.nonNull(userInfo)) {
            appUserInfoVO = convert.entityConvertVO(userInfo, AppUserInfoVo.class, false);
        }

        return appUserInfoVO;
    }

    /**
     * 添加app端用户
     *
     * @param dto
     * @return
     */
    @Override
    public int addAppUserInfo(AppUserInfoDto dto) {
        log.info("增加用户信息 appUserInfo={}", JSONObject.toJSONString(dto));
        AppUserInfo appUserInfo = new AppUserInfo();
        BeanUtils.copyProperties(dto, appUserInfo);
        // 设置默认值
        setDefaultValue(appUserInfo);
        return appUserInfoMapper.insertUserInfo(appUserInfo);
    }

    private void setDefaultValue(AppUserInfo appUserInfo) {
        // 默认昵称
        String name = "学员-" + appUserInfo.getUsername().substring(appUserInfo.getUsername().length() - 4);
        if (StringUtils.isEmpty(appUserInfo.getNickName())) {
            appUserInfo.setNickName(name);
        }
        if (StringUtils.isEmpty(appUserInfo.getFullName())) {
            appUserInfo.setFullName(name);
        }
        // 默认性别
        if (appUserInfo.getSex() == null) {
            appUserInfo.setSex("2"); // 设置性别未知
        }
        // 设置默认头像地址
        if (StringUtils.isEmpty(appUserInfo.getAvatar())) {
            appUserInfo.setAvatar(getAvatar(appUserInfo.getSex()));
        }
    }

    private String getAvatar(String sex) {
        // 默认头像地址
        switch (sex) {
            case "0":
                return manAvatar;
            case "1":
                return womanAvatar;
            default:
                return unKnowAvatar;
        }
    }

    /**
     * 更新或者保存用户信息
     *
     * @param appUserInfoDTO
     * @return
     */
    @Override
    public BaseResponse<AppUserInfoVo> saveOrUpdate(AppUserInfoDto appUserInfoDTO) {
        log.info("更新或者保存用户信息,appUserInfoDTO:{}", JSON.toJSONString(appUserInfoDTO));
        AppUserInfo appUserInfo = null;
        if ("0".equals(appUserInfoDTO.getUserType())) {
            // 如果是通过手机号码登录的用户, 检查是否绑定过微信登录
            AppUserInfo userInfo = appUserInfoMapper.findByPhoneNumberAndWechat(appUserInfoDTO.getPhoneNumber());
            if (Objects.nonNull(userInfo)) {
                appUserInfo = userInfo;
            } else {
                // 检查是否存在该手机的用户(预制订单注册的用户信息)
                AppUserInfo info = appUserInfoMapper.findByPhone(appUserInfoDTO.getPhoneNumber());
                if (Objects.nonNull(info)) {
                    appUserInfo = info;
                }
            }

        } else if ("1".equals(appUserInfoDTO.getUserType()) || "4".equals(appUserInfoDTO.getUserType())) {
            // 如果是微信登录的用户, 通过openId查询 或 电话查询
            appUserInfo = appUserInfoMapper.findByOpenId(appUserInfoDTO.getOpenId());

        } else if ("5".equals(appUserInfoDTO.getUserType())) {
            appUserInfo = appUserInfoMapper.findByUnionId(appUserInfoDTO.getUnionId());
            if (Objects.nonNull(appUserInfo)) {

                appUserInfo.setTencentOpenId(appUserInfoDTO.getTencentOpenId());
                appUserInfoDTO.setUsername(appUserInfo.getUsername());
                appUserInfoDTO.setUpdateUser(appUserInfo.getUpdateUser());
            }
        }

        log.info("account服务更新或者保存C端用户信息获取用户详情 Entity -> {}", appUserInfo);

        if (Objects.nonNull(appUserInfo)) {
            // 用户信息存在, 执行更新
            appUserInfo.setUsername(appUserInfoDTO.getUsername());
            appUserInfo.setUpdateUser(appUserInfoDTO.getUsername());
            Optional.ofNullable(appUserInfoDTO.getLoginDate()).ifPresent(appUserInfo::setLoginDate);
            appUserInfo.setUpdateTime(new Date());
            // 设置默认值
            setDefaultValue(appUserInfo);
            int result = appUserInfoMapper.update(appUserInfo);
            if (result > 0) {
                return BaseResponse.success();
            }

            return BaseResponse.error(CodeCons.ERROR_CODE, "更新C端用户信息失败!");
        }

        // 用户信息不存在, 执行新增
        AppUserInfo appUserInfo1 = convert.dtoConvertEntity(appUserInfoDTO, AppUserInfo.class, false);
        log.info("更新或者保存C端用户信息 DTO -> Entity :{}", appUserInfo1);
        long userId = uniqueService.getSnowKey();
        appUserInfo1.setUserId(userId);
        appUserInfo1.setCreateUser(appUserInfoDTO.getUsername());
        appUserInfo1.setCreateTime(new Date());
        // 设置默认值
        setDefaultValue(appUserInfo1);
        int result = appUserInfoMapper.insertUserInfo(appUserInfo1);
        if (result > 0) {
            // 同步潜客信息 TODO 手机号不为空时同步crm，待优化 - wuhaoran
            if (!StringUtils.isEmpty(appUserInfoDTO.getPhoneNumber())) {
                this.synMarketRelation(userId, appUserInfoDTO.getPhoneNumber());
            }
            return BaseResponse.success();
        }

        return BaseResponse.error(CodeCons.ERROR_CODE, "保存C端用户信息失败!");
    }

    /**
     * 更新用户基本信息
     *
     * @param appUserBaseInfoDto
     * @return
     */
    @Override
    public BaseResponse updateUserInfo(AppUserBaseInfoDto appUserBaseInfoDto) {
        List<AppUserInfo> appUserInfoByUserIdList = appUserInfoMapper.findAppUserInfoByUserIdList(Lists.newArrayList(appUserBaseInfoDto.getUserId()));
        if (appUserInfoByUserIdList == null || appUserInfoByUserIdList.size() == 0) {
            return BaseResponse.error(CodeConsEnum.USER_ID_NOT_EXIST.getCode(), CodeConsEnum.USER_ID_NOT_EXIST.getMsg());
        }
        AppUserInfo appUserInfo = new AppUserInfo();
        BeanUtils.copyProperties(appUserBaseInfoDto, appUserInfo);
        int updateResult = appUserInfoMapper.update(appUserInfo);
        return BaseResponse.success(updateResult);
    }

    /**
     * 根据openId获取是否已绑定手机号
     *
     * @param openId
     * @return
     */
    @Override
    public BaseResponse<Boolean> findPhoneNumBindStatus(String openId) {
        // 默认未绑定
        Boolean flag = false;
        AppUserInfo appUserInfo = appUserInfoMapper.findByOpenId(openId);
        if (Objects.nonNull(appUserInfo) && StringUtils.isNotBlank(appUserInfo.getPhoneNumber())) {
            flag = true;
        }

        return BaseResponse.success(flag);
    }

    /**
     * 用户绑定手机号码
     *
     * @param dto
     * @return
     */
    @Override
    public BaseResponse<AppUserInfoVo> bindPhoneNum(AppUserInfoDto dto) {
        // 先查询是否通过该手机号已经登录过, 存在直接修改; 不存在新增
        AppUserInfo appUserInfo = appUserInfoMapper.findUserByPhone(dto.getPhoneNumber());
        if (Objects.nonNull(appUserInfo)) {
            Long userId = appUserInfo.getUserId();
            // 通过openId绑定手机号
            AppUserInfo tmp = new AppUserInfo();
            tmp.setUserId(userId);
            tmp.setOpenId(dto.getOpenId());
            tmp.setUpdateUser(userId.toString());
            tmp.setUpdateTime(new Date());
            appUserInfoMapper.update(tmp);
            AppUserInfoVo vo = new AppUserInfoVo();
            BeanUtils.copyProperties(appUserInfo, vo);
            return BaseResponse.success(vo);
        }
        // 该手机号没有登录过, 通过openId修改
        appUserInfo = new AppUserInfo();
        appUserInfo.setOpenId(dto.getOpenId());
        appUserInfo.setPhoneNumber(dto.getPhoneNumber());
        appUserInfo.setUpdateUser(dto.getOpenId());
        appUserInfo.setUpdateTime(new Date());
        log.info("登录完成后绑定手机号码实体对象: {}", appUserInfo);

        int result = appUserInfoMapper.updateAppUserPhoneNumByOpenId(appUserInfo);
        if (result > 0) {
            AppUserInfoVo vo = new AppUserInfoVo();
            BeanUtils.copyProperties(appUserInfo, vo);
            // TODO 绑定手机号后同步crm，待优化 - wuhaoran
            AppUserInfo user = appUserInfoMapper.findByOpenId(dto.getOpenId());
            this.synMarketRelation(user.getUserId(), user.getPhoneNumber());
            return BaseResponse.success(vo);
        }

        return BaseResponse.error(CodeCons.ERROR_CODE, "用户绑定手机号码-手机号已未登录的用户更新失败!");
    }

    /**
     * 根据用户id集合获取用户信息
     *
     * @param userIds
     * @return
     */
    @Override
    public BaseResponse<List<AppUserInfoVo>> findAppUserInfoByUserIdList(List<Long> userIds) {
        // 参数为空直接返回空集合
        if (CollectionUtils.isEmpty(userIds)) {
            return BaseResponse.success(new ArrayList<>());
        }

        List<AppUserInfo> appUserInfoList = appUserInfoMapper.findAppUserInfoByUserIdList(userIds);
        if (CollectionUtils.isEmpty(appUserInfoList)) {
            return BaseResponse.success(new ArrayList<>());
        }

        // entity转成vo
        List<AppUserInfoVo> userInfoVOList = convert.entityConvertVO(appUserInfoList, AppUserInfoVo.class, false);
        return BaseResponse.success(userInfoVOList);
    }

    /**
     * crm系统创建的用户信息同步
     *
     * @param dto
     * @return
     */
    @Override
    public BaseResponse<AppUserInfoVo> registerAppUserInfoByCRM(AppUserInfoDto dto) {
        AppUserInfoVo appUserInfoVo = registerAppUserInfo(dto);
        this.synMarketRelation(appUserInfoVo.getUserId(), appUserInfoVo.getPhoneNumber());
        log.info("crm系统创建的用户信息同步关联关系 {}, {}", appUserInfoVo.getUserId(), appUserInfoVo.getPhoneNumber());
        return BaseResponse.success(appUserInfoVo);
    }

    public AppUserInfoVo registerAppUserInfo(AppUserInfoDto dto) {
        // 根据用户名获取用户信息, 若存在直接返回
        AppUserInfo appUserInfo = appUserInfoMapper.findByUsername(dto.getPhoneNumber());
        if (Objects.nonNull(appUserInfo)) {
            AppUserInfoVo appUserInfoVO = convert.entityConvertVO(appUserInfo, AppUserInfoVo.class, false);
            return appUserInfoVO;
        }
        // 否则注册用户信息后返回
        AppUserInfo userInfo = convert.dtoConvertEntity(dto, AppUserInfo.class, false);
        log.info("crm系统创建的用户信息同步 DTO -> Entity: {}", userInfo);
        long userId = uniqueService.getSnowKey();
        userInfo.setUserId(userId);
        userInfo.setUsername(dto.getPhoneNumber());
        userInfo.setUserType("0");
        userInfo.setFullName(dto.getFullName());
        userInfo.setPassword(dto.getPhoneNumber());
        userInfo.setCreateUser(dto.getPhoneNumber());
        userInfo.setCreateTime(new Date());
        setDefaultValue(userInfo);
        int result = appUserInfoMapper.insertUserInfo(userInfo);
        AppUserInfoVo appUserInfoVO = convert.entityConvertVO(userInfo, AppUserInfoVo.class, false);
        return appUserInfoVO;
    }

    /**
     * C端用户新增成功后同步信息到潜客信息关联表中
     *
     * @param userId
     * @param phoneNumber
     * @return
     */
    public BaseResponse synMarketRelation(Long userId, String phoneNumber) {
        // 同步潜客信息
        CustomerUserRelationInsertDTO customerUserRelationInsertDTO = new CustomerUserRelationInsertDTO();
        customerUserRelationInsertDTO.setUserId(userId);
        customerUserRelationInsertDTO.setPhone(phoneNumber);
        BaseResponse baseResponse = marketFeign.inset(customerUserRelationInsertDTO);
        if (Objects.isNull(baseResponse) || baseResponse.getCode() != CodeCons.SUCCESS_CODE) {
            return BaseResponse.error(CodeCons.ERROR_CODE, "account服务注册成功后同步潜客信息失败!");
        }

        return BaseResponse.success("同步潜客信息关联关系成功!");
    }

    /**
     * @param userIds
     * @description 批量查询
     * @author wn
     * @updateTime 2021/11/8
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.domain.account.entity.SysUserInfo>
     */
    @Override
    public BaseResponse<List<SysUserItemVo>> getSysUserByIds(List<Long> userIds) {
        List<SysUserItemVo> vos = sysUserInfoDao.getSysUserByIds(userIds);
        return BaseResponse.success(vos);
    }

    @Override
    public BaseResponse<AppUserBaseVo> getAppUserInfoByUserId(Long userId) {
        List<AppUserInfo> users = appUserInfoMapper.findAppUserInfoByUserIdList(Collections.singletonList(userId));
        if (CollectionUtils.isEmpty(users)) {
            return BaseResponse.error(CodeConsEnum.ACCOUNT_STUDENT_UNIDENTIFIED_USER_ID.getCode(), CodeConsEnum.ACCOUNT_STUDENT_UNIDENTIFIED_USER_ID.getMsg());
        }
        AppUserBaseVo baseVo = new AppUserBaseVo();
        BeanUtils.copyProperties(users.get(0), baseVo);
        return BaseResponse.success(baseVo);
    }

    @Override
    public BaseResponse<List<SysUserDictVo>> getSysUserDicts(String name) {
        List<SysUserDictVo> dicts = sysUserInfoDao.selectAllSysUserDicts(name);
        return BaseResponse.success(dicts == null ? Collections.emptyList() : dicts);
    }


    @Override
    public BaseResponse<List<SysUserDictVo>> getSysAndAgentUserDicts(String name) {
        List<SysUserDictVo> sysUsers = sysUserInfoDao.selectAllSysUserDicts(name);
        List<SysUserDictVo> agentUsers = sysUserAgentService.getAgentUserDicts(name);
        List<SysUserDictVo> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(sysUsers)) {
            result.addAll(sysUsers);
        }
        if (!CollectionUtils.isEmpty(agentUsers)) {
            result.addAll(agentUsers);
        }
        return BaseResponse.success(result);
    }


    @Override
    public BaseResponse<List<SysUserDictVo>> getUsernames(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return BaseResponse.success(Collections.emptyList());
        }
        List<SysUserDictVo> result = sysUserInfoDao.selectUserNameByUserIds(userIds);
        if (CollectionUtils.isEmpty(result)) {
            return BaseResponse.success(Collections.emptyList());
        }
        return BaseResponse.success(result);
    }

    @Override
    public BaseResponse<AppUserInfoVo> getAppUserByPhone(String phone) {
        AppUserInfo info = appUserInfoMapper.findByPhone(phone);
        if (info != null) {
            AppUserInfoVo vo = new AppUserInfoVo();
            BeanUtils.copyProperties(info, vo);
            return BaseResponse.success(vo);
        }
        return BaseResponse.success(null);
    }

    @Override
    public BaseResponse<List<AppUserInfoVo>> getAppUserByPhoneOrName(String phoneOrName) {
        List<AppUserInfo> infos = appUserInfoMapper.findByPhoneOrName(phoneOrName);
        if (CollectionUtils.isEmpty(infos)) {
            return BaseResponse.success(Collections.emptyList());
        }
        List<AppUserInfoVo> vos = infos.stream().map(o -> {
            AppUserInfoVo vo = new AppUserInfoVo();
            BeanUtils.copyProperties(o, vo);
            return vo;
        }).collect(Collectors.toList());
        return BaseResponse.success(vos);
    }

    @Override
    public BaseResponse<List<AppUserDictVo>> getAppUsers(String name) {
        List<AppUserDictVo> result = appUserInfoMapper.findByFullName(name);
        if (CollectionUtils.isEmpty(result)) {
            return BaseResponse.success(Collections.emptyList());
        }
        return BaseResponse.success(result);
    }

    /**
     * 根据手机号查询用户信息
     *
     * @param phone
     * @return
     */
    @Override
    public BaseResponse<SysUserInfo> getSysUserByPhone(String phone) {
        SysUserInfo sysUserInfo = sysUserInfoDao.getSysUserByPhone(phone);
        return BaseResponse.success(sysUserInfo);
    }

    @Override
    public BaseResponse logout(String userId) {
        log.info("APP用户注销 userId {}", userId);
        if (StringUtil.isBlank(userId)) {
            log.error("登录用户信息获取失败！userId {}", userId);
            return BaseResponse.error(10001, "登录用户信息获取失败,请重新登录！");
        }
        //查询用户是否存在
        List<AppUserInfo> users = appUserInfoMapper.findAppUserInfoByUserIdList(Collections.singletonList(Long.valueOf(userId)));
        if (CollectionUtils.isEmpty(users)) {
            log.error("用户信息不存在或已删除！userId {}", userId);
            return BaseResponse.error(10001, "用户信息不存在或已删除");
        }
        //操作用户信息，完成已停用与已删除状态的修改
        Integer upCount = appUserInfoMapper.updateLogout(Long.valueOf(userId));
        if (upCount.equals(0)) {
            log.error("用户信息不存在或已删除,数据操作失败！userId {}", userId);
            return BaseResponse.error(10001, "用户信息不存在或已删除,数据操作失败");
        }
        return BaseResponse.success();
    }

    @Override
    public BaseResponse<AppUserInfoVo> byUserId(Long userId) {
        log.info("APP用户根据userId查询信息 userId {}", userId);
        AppUserInfo appUserInfo = appUserInfoMapper.findById(userId);
        if (Objects.isNull(appUserInfo)) {
            log.error("用户信息不存在或已删除！userId {}", userId);
            return BaseResponse.error(10001, "用户信息不存在或已删除");
        }
        AppUserInfoVo appUserInfoVo = new AppUserInfoVo();
        BeanUtils.copyProperties(appUserInfo, appUserInfoVo);
        return BaseResponse.success(appUserInfoVo);
    }


    @Override
    public KtsUsersVO getEduxlySysUserInfo(SysUserInfoDto dto) {
        log.info("查询用户信息 sysUserInfoDTO={} ", dto);
        //通过查询 教育云用户表 获得用户信息

        KtsUsersVO ktsUsersVO = new KtsUsersVO();
        //校验来源
//        if (CollectionUtils.isEmpty(userInfo) || this.checkSource(userInfo.get(ZERO).getId(),"sysAdmin")) {
//            return ktsUsersVO;
//        }

        if ("sysAdmin".equals(dto.getSource())) {
            List<KtsUsers>  userInfo = ktsUsersMapper.select(KtsUsers.builder().username(dto.getPhoneNum()).isAdmin(true).build());
            if (!CollectionUtils.isEmpty(userInfo)) {
                KtsUsers ktsUsers = userInfo.get(ZERO);
                BeanUtils.copyProperties(ktsUsers,ktsUsersVO);
                ktsUsersVO.setUserDataUuid(ZERO);
                ktsUsersVO.setOfficeId(ZERO);
                ktsUsersVO.setOfficeTreePath(ZEROStr);
                ktsUsersVO.setStatus(ktsUsers.getStatus()?"1":"0");
            }else {
                return ktsUsersVO;
            }
        }
        Integer userId = ktsUsersVO.getId();
        Long userIdL = Long.valueOf(userId);
        SysRole sysRole = new SysRole();
        log.info("userId={} ", userId);
        BaseResponse<List<SysUser>> baseResponse;
        //如果是超管 officId&officeTreePath
        sysRole.setRoleName(ADMIN);
        baseResponse = xinLIRoleFeign.getUsersByUserId(sysRole);
        if (Objects.nonNull(baseResponse) && baseResponse.getCode() == CodeCons.SUCCESS_CODE) {
            log.info("超管={} ", baseResponse.toString());
            List<SysUser> data = baseResponse.getData();
            if (!CollectionUtils.isEmpty(data)) {
                List<Long> collect = data.stream().map(SysUser::getUserId).collect(Collectors.toList());
                if (collect.contains(userIdL)) {
                    ktsUsersVO.setUserDataUuid(ZERO);
                    ktsUsersVO.setOfficeId(ZERO);
                    ktsUsersVO.setOfficeTreePath(ZEROStr);
                }
            }
        }
        //咨询机构
        sysRole.setRoleName(ZIXUNORG);
        baseResponse = xinLIRoleFeign.getUsersByUserId(sysRole);
        if (Objects.nonNull(baseResponse) && baseResponse.getCode() == CodeCons.SUCCESS_CODE) {
            log.info("咨询机构={} ", baseResponse);
            //如果咨询师不为null，看下是否包含当前用户
            List<SysUser> data = baseResponse.getData();
            if (!CollectionUtils.isEmpty(data)) {
                List<Long> scheduleList = data.stream().map(SysUser::getUserId).collect(Collectors.toList());
                if (scheduleList.contains(userIdL)) {
                    List<KtsUserData> userData = ktsUserDataMapper.select(KtsUserData.builder().userId(userId).source(SCHEDULE).status(true).build());
                    if (!CollectionUtils.isEmpty(userData)) {
                        KtsUserData ktsUserData = userData.get(ZERO);
                        ktsUsersVO.setUserDataUuid(ZERO);
                        ktsUsersVO.setOfficeId(ktsUserData.getOfficeId());
                        ktsUsersVO.setOfficeTreePath(ktsUserData.getOfficeTreePath());
                    }
                }
            }
        }

        //查出咨询师角色下所有人员
        sysRole.setRoleName(ZIXUNSHI);
        baseResponse = xinLIRoleFeign.getUsersByUserId(sysRole);
        if (Objects.nonNull(baseResponse) && baseResponse.getCode() == CodeCons.SUCCESS_CODE) {
            //如果咨询师不为null，看下是否包含当前用户
            log.info("咨询师={} ", baseResponse);
            List<SysUser> data = baseResponse.getData();
            if (!CollectionUtils.isEmpty(data)) {
                List<Long> collect = data.stream().map(SysUser::getUserId).collect(Collectors.toList());
                if (collect.contains(userIdL)) {
                    List<KtsUserData> userData = ktsUserDataMapper.select(KtsUserData.builder().userId(userId).source(CONSULTANT).status(true).build());
                    if (!CollectionUtils.isEmpty(userData)) {
                        KtsUserData ktsUserData = userData.get(ZERO);
                        ktsUsersVO.setUserDataUuid(ktsUserData.getUuid());
                        ktsUsersVO.setOfficeId(ktsUserData.getOfficeId());
                        ktsUsersVO.setOfficeTreePath(ktsUserData.getOfficeTreePath());
                    }
                }
            }
        }

        //心里老师
        sysRole.setRoleName(PSYCHOLOGY_TEACHER);
        baseResponse = xinLIRoleFeign.getUsersByUserId(sysRole);
        log.info("心里老师={} ", baseResponse);
        if (Objects.nonNull(baseResponse) && baseResponse.getCode() == CodeCons.SUCCESS_CODE) {
            List<SysUser>  data = baseResponse.getData();
            if (!CollectionUtils.isEmpty(data)) {
                List<Long> psyteacherCollect = data.stream().map(SysUser::getUserId).collect(Collectors.toList());
                if (psyteacherCollect.contains(userIdL)) {
                    List<KtsUserData> userData = ktsUserDataMapper.select(KtsUserData.builder().userId(userId).source(PSYTEACHER).status(true).build());
                    if (!CollectionUtils.isEmpty(userData)) {
                        KtsUserData ktsUserData = userData.get(ZERO);
                        ktsUsersVO.setUserDataUuid(ktsUserData.getUuid());
                        ktsUsersVO.setOfficeId(ktsUserData.getOfficeId());
                        ktsUsersVO.setOfficeTreePath(ktsUserData.getOfficeTreePath());
                    }
                }
            }
        }


        //教育局管理员
        List<KtsOrgUsers> bureau = ktsOrgUsersMapper.select(KtsOrgUsers.builder().userId(userId).type(BUREAU).build());
        if (!CollectionUtils.isEmpty(bureau)) {
            List<KtsOffice> ktsOfficeList = ktsOfficeMapper.select(KtsOffice.builder().id(bureau.get(ZERO).getTypeId()).type(BUREAU).build());
            if (!CollectionUtils.isEmpty(ktsOfficeList)) {
                KtsOffice ktsOffice = ktsOfficeList.get(ZERO);
                ktsUsersVO.setUserDataUuid(ZERO);
                ktsUsersVO.setOfficeId(ktsOffice.getId());
                ktsUsersVO.setOfficeTreePath(ktsOffice.getTreePath());
            }
        }
        //学校管理员
        List<KtsOrgUsers> school = ktsOrgUsersMapper.select(KtsOrgUsers.builder().userId(userId).type(SCHOOL).build());
        if (!CollectionUtils.isEmpty(school)) {
            List<KtsOffice> ktsOfficeList = ktsOfficeMapper.select(KtsOffice.builder().id(school.get(ZERO).getTypeId()).type(SCHOOL).build());
            if (!CollectionUtils.isEmpty(ktsOfficeList)) {
                KtsOffice ktsOffice = ktsOfficeList.get(ZERO);
                ktsUsersVO.setUserDataUuid(ZERO);
                ktsUsersVO.setOfficeId(ktsOffice.getId());
                ktsUsersVO.setOfficeTreePath(ktsOffice.getTreePath());
            }
        }
        log.info("最终结果={} ", JSONObject.toJSONString(ktsUsersVO));
        return ktsUsersVO;
    }


    //校验该用户的来源是否存在
    private boolean checkSource(Integer userId, String source) {
        //校验用户来源类型是否存在
        KtsUserData ktsUserData = new KtsUserData();
        ktsUserData.setUserId(userId);
        ktsUserData.setSource(source);
        ktsUserData.setState(true);
        List<KtsUserData> userSourceList = ktsUserDataMapper.select(ktsUserData);

        return CollectionUtils.isEmpty(userSourceList);
    }


    @Override
    public KtsUsersVO getEduxlyIdcardUserInfo(SysUserInfoDto dto) {
        log.info("查询用户信息 sysUserInfoDTO={} ", dto);
        //通过查询 教育云用户表 获得用户信息
        KtsUsersVO ktsUsersVO = new KtsUsersVO();
        //校验来源
        List<KtsUserData> select = ktsUserDataMapper.selectByIdcardSourceStateDelete(dto.getUserName(),dto.getSource());
        if (CollectionUtils.isEmpty(select)) {
            return ktsUsersVO;
        }
        KtsUserData ktsUserData = select.get(ZERO);
        ktsUsersVO.setUsername(ktsUserData.getIdcard());
        ktsUsersVO.setPassword(dto.getPassword());
        ktsUsersVO.setUserDataUuid(ktsUserData.getUuid());
        ktsUsersVO.setOfficeId(ktsUserData.getOfficeId());
        ktsUsersVO.setOfficeTreePath(ktsUserData.getOfficeTreePath());
        ktsUsersVO.setId(ktsUserData.getUserId());
        ktsUsersVO.setStatus(ktsUserData.getStatus()?"1":"0");
        return ktsUsersVO;
    }
    @Resource
    private KtsBackendUserSearchMapper userDao;
    @Override
    public KtsUsersVO getEduxlyPhoneInfo(String phone,String source) {
        log.info("查询用户信息 phone={},source={} ", phone,source);
        //通过查询 教育云用户表 获得用户信息
        KtsUsersVO ktsUsersVO = new KtsUsersVO();
        List<KtsUsers> userInfo = ktsUsersMapper.select(KtsUsers.builder().phone(phone).build());
        log.info("查询用户信息结果 userInfo={}", userInfo);
        if (CollectionUtils.isEmpty(userInfo)) {
            return ktsUsersVO;
        }
        List<KtsUserData> select = ktsUserDataMapper.select(KtsUserData.builder().userId(userInfo.get(ZERO).getId()).source(source).build());
        BeanUtils.copyProperties(userInfo.get(0),ktsUsersVO);
        ktsUsersVO.setUserDataUuid(ZERO);
        if (!CollectionUtils.isEmpty(select)) {
            KtsUserData ktsUserData = select.get(ZERO);
            ktsUsersVO.setStatus(ktsUserData.getStatus()?"1":"0");
            if (CONSULTANT.equals(source) || PSYTEACHER.equals(source)) {
                ktsUsersVO.setUserDataUuid(ktsUserData.getUuid());
            }
        }

        return ktsUsersVO;
   }
    public BaseResponse<AppUserInfoVo> registerAppUserInfoByAgent(AppUserInfoDto dto) {
        AppUserInfoVo appUserInfoVo = registerAppUserInfo(dto);
        return BaseResponse.success(appUserInfoVo);
    }

    /**
     * 根据条件查询sysUser
     *
     * @param searchParamDto
     * @return
     */
    @Override
    public BaseResponse<PageResult<SysUserDictVo>> searchSysUser(SysUserSearchParamDto searchParamDto) {
        Integer pageNum = searchParamDto.getPageNum();
        Integer pageSize = searchParamDto.getPageSize();
        Page<SysUserDictVo> page = PageHelper.startPage(pageNum, pageSize);
        List<SysUserDictVo> sysUserDictVos = sysUserInfoDao.searchSysUser(searchParamDto);
        PageResult pageResult = new PageResult();
        pageResult.setTotal(page.getTotal());
        pageResult.setPageDataList(sysUserDictVos);
        return BaseResponse.success(pageResult);
    }

    /**
     * @Description 根据用户Id查询数据库中是否存在该用户
     * @param: userId
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<java.util.Map>
     * @Author: hongyu.guo
     * @Date: 2022/2/23 10:05
     */


    @Override
    @LogPrint
    public BaseResponse<AppUserInfoVo> getUserByOpenId(AppUserInfoDto appUserInfoDto) {
        AppUserInfoVo appUserInfoVo = appUserInfoMapper.getUserByOpenId(appUserInfoDto);
        if (Objects.isNull(appUserInfoVo)) {
            log.info("用户信息不存在 {}", JSONObject.toJSONString(appUserInfoDto));
            return BaseResponse.error(CodeConsEnum.USER_ID_NOT_EXIST);
        }
        AppUserInfo appUserInfo = new AppUserInfo();
        BeanUtils.copyProperties(appUserInfoDto,appUserInfo);
        appUserInfo.setUserId(appUserInfoVo.getUserId());
        appUserInfoMapper.updateAppUserInfoByUserId(appUserInfo);
        return BaseResponse.success(appUserInfoVo);

    }

    @Override
    public BaseResponse<AppUserInfoVo> bindWechaTPhoneNum(AppUserInfoDto dto) {
        // 先查询是否通过该手机号已经登录过, 存在直接修改; 不存在新增
        AppUserInfo appUserInfo = appUserInfoMapper.findByUsername(dto.getPhoneNumber());
        if (Objects.nonNull(appUserInfo)) {
            Long userId = appUserInfo.getUserId();
            // 通过openId绑定手机号
            AppUserInfo tmp = new AppUserInfo();
            BeanUtils.copyProperties(dto, tmp);
            tmp.setNickName(StringUtils.isNotBlank(appUserInfo.getNickName())?appUserInfo.getNickName():dto.getNickName());
            tmp.setSex(StringUtils.isNotBlank(appUserInfo.getSex())?appUserInfo.getSex():dto.getSex());
            tmp.setAvatar(StringUtils.isNotBlank(appUserInfo.getAvatar())?appUserInfo.getAvatar():dto.getAvatar());
            tmp.setUserId(userId);
            appUserInfoMapper.update(tmp);
            AppUserInfoVo vo = new AppUserInfoVo();
            BeanUtils.copyProperties(vo, tmp);
            return BaseResponse.success(vo);
        }
        // 该手机号没有登录过, 通过openId修改
        appUserInfo = new AppUserInfo();
        BeanUtils.copyProperties(dto, appUserInfo);
        appUserInfo.setUserId(uniqueService.getSnowKey());
        appUserInfo.setUsername(dto.getUnionId());
        appUserInfo.setPassword(dto.getUnionId());
        appUserInfo.setOpenId(dto.getOpenId());
        appUserInfo.setScanOpenId(dto.getScanOpenId());
        appUserInfo.setPhoneNumber(dto.getPhoneNumber());
        appUserInfo.setUpdateUser(dto.getOpenId());
        appUserInfo.setUpdateTime(new Date());
        log.info("登录完成后绑定手机号码实体对象: {}", appUserInfo);

        int result = appUserInfoMapper.insertUserInfo(appUserInfo);
        if (result > 0) {
            AppUserInfoVo vo = new AppUserInfoVo();
            BeanUtils.copyProperties(appUserInfo, vo);
            // TODO 绑定手机号后同步crm，待优化 - wuhaoran
            AppUserInfo user = appUserInfoMapper.findByOpenId(dto.getOpenId());
            this.synMarketRelation(user.getUserId(), user.getPhoneNumber());
            return BaseResponse.success(vo);
        }

        return BaseResponse.error(CodeCons.ERROR_CODE, "用户绑定手机号码-手机号已未登录的用户更新失败!");
    }


    /**
     * @Description 根据用户Id查询数据库中是否存在该用户
     * @param: userId
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<java.util.Map>
     * @Author: hongyu.guo
     * @Date: 2022/2/23 10:05
     */
    @Override
    public BaseResponse<Map<String, Integer>> getCountByUserId(Long userId) {
        int count = sysUserInfoDao.getCountByUserId(userId);
        HashMap<String, Integer> map = Maps.newHashMap();
        map.put("count", count);
        return BaseResponse.success(map);
    }

    @Override
    public BaseResponse<AppUserBalanceVo> balanceByUserId(Long userId) {
        AppUserInfo appUserInfo = appUserInfoMapper.findById(userId);
        if (Objects.isNull(appUserInfo)) {
            log.error("用户信息不存在或已删除！userId {}", userId);
            return BaseResponse.error(10001, "用户信息不存在或已删除");
        }
        log.info("获取当前用户信息：{}", appUserInfo);
        AppUserBalanceVo build = new AppUserBalanceVo();
        build.setUserId(appUserInfo.getUserId());
        build.setBalance(appUserInfo.getBalance());
        build.setUserName(appUserInfo.getUsername());
        return BaseResponse.success(build);
    }

    @Override
    @Transactional
    public BaseResponse<Boolean> balanceConsume(SysAccountUserBalanceDTO userBalanceDTO) {
        //用户 + 消费订单锁
        // String key = String.format(RedisConstants.CGZD_ACCOUNT_BALANCE_ORDER_STR, userBalanceDTO.getUserId(),
        //         userBalanceDTO.getOrderId());
        //订单锁
        String orderKey = String.format(RedisConstants.CGZD_ACCOUNT_ORDER_STR, userBalanceDTO.getOrderId());
        AppUserInfo appUserInfo = null;
        try {
            //0,消费加锁先
            log.info("APP用户订单消费余额加锁：{}", orderKey);
            Boolean setnx = redisUtil.setnx(orderKey, orderKey, 60L, TimeUnit.SECONDS);
            if (!setnx) {
                log.error("用户当前已经在处理该订单，只能有一个消费者处理，{},{}", orderKey, JSON.toJSONString(userBalanceDTO));
                return BaseResponse.error(CodeCons.ERROR_CODE, "用户当前已经存在支付订单，只能有一笔消费");
            }
            log.info("APP用户订单消费余额加锁成功：{}", orderKey);
            //验证订单是否存在就当前订单是否为可支付状态
            BaseResponse<SysOrderDetailVO> orderDetail = orderFeign.getOrderDetailByMainId(userBalanceDTO.getOrderId());
            log.info("订单信息：{}", orderDetail);
            if (orderDetail.getCode() != CodeConsEnum.SUCCESS_CODE.getCode()) {
                log.error("用户订单{}不存在", userBalanceDTO.getOrderId());
                return BaseResponse.error(CodeCons.ERROR_CODE, "用户订单{" + userBalanceDTO.getOrderId() + "}不存在");
            }
            if (orderDetail.getData().getOrderStatus().intValue() != 2) {
                log.error("订单状态非待支付状态放弃处理", userBalanceDTO.getOrderId());
                return BaseResponse.error(CodeCons.ERROR_CODE, "订单状态非待支付状态放弃处理");
            }
            log.info("用户当前订单状态:{}", orderDetail.getData().getPayStatus());
            //获取用户信息
            appUserInfo = appUserInfoMapper.findById(userBalanceDTO.getUserId());
            log.info("APP用户订单消费当前用户：{}", appUserInfo);
            if (Objects.isNull(appUserInfo)) {
                log.error("用户信息不存在或已删除！userId {}", userBalanceDTO.getUserId());
                return BaseResponse.error(CodeConsEnum.USER_ID_NOT_EXIST);
            }
            log.info("APP用户订单消费当前余额：{}，消费金额", appUserInfo.getBalance(), userBalanceDTO.getPayAmount());
            if (appUserInfo.getBalance() < userBalanceDTO.getPayAmount()) {
                log.error("余额不足无法完成支付{}！userId {}", appUserInfo.getBalance(), userBalanceDTO.getUserId());
                return BaseResponse.error(CodeCons.ERROR_CODE, "余额不足无法完成支付");
            }
            //现有余额 - 消费金额
            Long balance = appUserInfo.getBalance() - userBalanceDTO.getPayAmount();
            log.info("APP用户订单消费余额剩余：{}", balance);
            AppUserInfo buildUser = AppUserInfo.builder().userId(appUserInfo.getUserId())
                    .nowBlance(appUserInfo.getBalance())
                    .balance(balance)
                    .build();

            //消费时间
            userBalanceDTO.setPayTime(LocalDateTime.now());
            userBalanceDTO.setPayStatus(PayEnum.PAY_SUCCESS.getCode());
            SysAccountBalance accountBalance = SysAccountBalance.initSysAccountBalance(userBalanceDTO,
                    userBalanceDTO.getUserId(), uniqueService.getSnowKey());
            //支出类型
            accountBalance.setSourceType(2);
            accountBalance.setId(uniqueService.getSnowKey());
            /**
             * 保存余额，保存支出流水
             */
            log.info("APP用户订单消费更新余额：{}，保存消费流水:{}", buildUser, accountBalance);
            sysAccountBalanceService.updateUserBalanceAndSaveAccountBalance(buildUser, accountBalance);
            //异步发送消息告知消费成功
            log.info("异步发送消息告知消费成功:{}", userBalanceDTO);
            commonMqService.sendAccountBalanceConsumeMsg(userBalanceDTO);
            //订单消费成功暂存24H,防止重复消费
            redisUtil.setCacheObject(orderKey, orderKey, 24L, TimeUnit.HOURS);
        } catch (Exception e) {
            redisUtil.deleteObject(orderKey);
            log.error("系统直接调用发生了异常，{}", ExceptionUtil.getMessage(e));
            return BaseResponse.error(CodeConsEnum.ERROR_CODE);
        }
        return BaseResponse.success(true);
    }
}
