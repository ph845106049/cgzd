package com.cgzd.domain.account.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.PayAddStudentDto;
import com.cgzd.common.account.dto.SysStudentDto;
import com.cgzd.common.account.dto.SysStudentNameCardDto;
import com.cgzd.common.account.dto.SysStudentSearchDto;
import com.cgzd.common.account.vo.*;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.market.pojo.vo.CustomerInfoVO;
import com.cgzd.common.market.pojo.vo.CustomerLinkmanVO;
import com.cgzd.common.market.pojo.vo.account.CounselorInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.DateUtil;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.common.util.SensitiveInfoUtil;
import com.cgzd.common.util.bean.BeanUtils;
import com.cgzd.domain.account.entity.AppUserInfo;
import com.cgzd.domain.account.entity.SysStudent;
import com.cgzd.domain.account.mapper.primary.AppUserInfoMapper;
import com.cgzd.domain.account.mapper.primary.SysStudentMapper;
import com.cgzd.domain.account.service.AccountService;
import com.cgzd.domain.account.service.SysStudentService;
import com.cgzd.domain.account.service.SysStudentTagService;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.feign.RoleFeign;
import com.cgzd.feign.market.feign.MarketFeign;
import com.cgzd.learning.feign.UserProjectFeign;
import com.cgzd.learning.feign.UserResourceRecordFeign;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * 学员管理实现类
 *
 * @author haoran wu
 * @date 2021-11-17
 */
@Service
@Slf4j
public class SysStudentServiceImpl implements SysStudentService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private SysStudentMapper sysStudentMapper;

    @Resource
    private AppUserInfoMapper appUserInfoMapper;

    @Resource
    private AccountService accountService;

    @Resource
    private SysStudentTagService sysStudentTagService;

    @Resource
    private MarketFeign marketFeign;

    @Resource
    private UserProjectFeign userProjectFeign;

    @Resource
    private UserResourceRecordFeign userResourceRecordFeign;

    @Resource
    private RoleFeign roleFeign;

    @Resource
    private UniqueService uniqueService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysStudentVo createStudent(PayAddStudentDto payAddStudentDto) {
        Long id = Long.valueOf(payAddStudentDto.getUserId());
        // 校验是否已经生产学员
        SysStudent student = sysStudentMapper.selectByUserId(id);
        if (student != null) {
            //如果学员已存在 则需要更新学员的学习有效期
            if (null == student.getStudyEndTime() || cn.hutool.core.date.DateUtil.compare(payAddStudentDto.getStudyEndTime(), student.getStudyEndTime()) > 0) {
                SysStudent sysStudent = SysStudent.builder().id(student.getId()).updateTime(LocalDateTime.now())
                        .studyEndTime(payAddStudentDto.getStudyEndTime()).build();
                sysStudentMapper.updateById(sysStudent);
            }
            return convertToVo(student);
        }

        // 校验用户是否存在
        checkAndGetByUserId(id);
        // 根据userId获取潜客信息
        CustomerInfoVO customer = getCustomer(id);
        // 封装
        SysStudent sysStudent = convertToInsertObj(id, customer);
        sysStudent.setStudyEndTime(payAddStudentDto.getStudyEndTime());
        // 插入 --> 失败 抛出异常
        if (sysStudentMapper.insert(sysStudent) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_INSERT_ERROR);
        }
        if (!StringUtils.isEmpty(sysStudent.getFullName())) {
            AppUserInfo userInfo = new AppUserInfo();
            userInfo.setFullName(sysStudent.getFullName());
            userInfo.setUserId(id);
            if (appUserInfoMapper.update(userInfo) <= ROWS_ZERO) {
                throw new CgzdBaseException(CodeCons.ERROR_CODE, "更新app用户信息失败");
            }
        }
        // 返回新建学员信息
        return convertToVo(sysStudent);
    }

    private CustomerInfoVO getCustomer(Long id) {
        BaseResponse<CustomerInfoVO> result = marketFeign.infoByUserId(id);
        log.info("获取潜客信息, result = {}", result);
        if (result != null && result.getData() != null) {
            return result.getData();
        }
        log.warn("get customer by user id failed, userId = {}", id);
        return null;
    }

    @Override
    public void updateStudent(SysStudentDto dto) {
        // 校验学员id
        checkIdExists(dto.getId());
        // 封装实体
        SysStudent sysStudent = transferToUpdateObj(dto);
        // 更新 ---> 失败，抛出异常
        if (sysStudentMapper.updateById(sysStudent) <= ROWS_ZERO) {
            log.info("update student error, entity = {}", JSONObject.toJSONString(sysStudent));
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_UPDATE_ERROR);
        }
    }

    @Override
    public PageInfo<SysStudentItemVo> getStudentPageList(SysStudentSearchDto dto, Long userId) {
        BaseResponse<List<Long>> result = roleFeign.getUsersByUserId(userId);
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            log.warn("can not find users by userId = {}", userId);
            //未查询到子级部门用户的异常
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_UNIDENTIFIED_USER_ID);
        }
        List<Long> userList = result.getData();
        log.info("查询本岗位及以下岗位userIdList入参userId:{},出参:{}", userId, JSONObject.toJSONString(userList));

        dto.setUserList(userList);
        dto.setLoginUserId(userId);
        PageHelper.startPage(dto.getPageNum(), dto.getPageSize());
        List<SysStudentItemVo> list = sysStudentMapper.getActiveStudentList(dto);
        log.info("查询本岗位及以下岗位学员列表userId:{}，列表{}", userId, JSONObject.toJSONString(list));
        if (CollectionUtils.isEmpty(list)) {
            return new PageInfo<>(Collections.emptyList());
        }
        List<Long> userIds = list.stream().map(l -> Long.valueOf(l.getUserId())).collect(Collectors.toList());
        // 获取学员项目数
        Map<Long, Integer> projectCounts = getProjectCounts(userIds);
        // 获取学员已学习时长
        Map<Long, Integer> durations = getDurations(userIds);
        // 获取顾问
        Map<Long, SysCounselorInfoVo> counselorMap = getCounselorMap(userIds);
        // 参数赋值
        list.forEach(vo -> {
            Optional.ofNullable(vo.getBirthday()).ifPresent(b -> vo.setAge(DateUtil.getAge(b)));
            // 设置项目数
            Integer count = projectCounts.get(Long.valueOf(vo.getUserId()));
            vo.setProjectCount(count == null ? 0 : count);
            // 设置课程顾问
            Optional.ofNullable(counselorMap.get(Long.parseLong(vo.getUserId()))).ifPresent(s -> {
                vo.setCounselorId(s.getCounselorId());
                vo.setCourseConsultant(s.getCounselorName());
            });
            // 设置学习时长RF
            Integer duration = durations.get(Long.valueOf(vo.getUserId()));
            vo.setLearningTime(duration == null ? 0 : duration);
            // 手机号脱敏
            vo.setPhone(hidePhone(vo.getPhone()));
        });
        return new PageInfo<>(list);
    }

    private Map<Long, Integer> getProjectCounts(List<Long> userIds) {
        BaseResponse<Map<Long, Integer>> result = userProjectFeign.countByUserIds(userIds);
        log.info("get project count by user_id list, parameter = {}, result = {}", JSONObject.toJSONString(userIds)
                , JSONObject.toJSONString(result));
        if (result == null || result.getData() == null) {
            log.warn("can not find project count by user_id list, parameter = {}", JSONObject.toJSONString(userIds));
            return new HashMap<>();
        }
        return result.getData();
    }

    private Map<Long, Integer> getDurations(List<Long> userIds) {
        BaseResponse<Map<Long, Integer>> result = userResourceRecordFeign.durationByUserId(userIds);
        log.info("get durations by user_id list, parameter = {}, result = {}", JSONObject.toJSONString(userIds)
                , JSONObject.toJSONString(result));
        if (result == null || result.getData() == null) {
            log.warn("can not find durations by user_id list, parameter = {}", JSONObject.toJSONString(userIds));
            return new HashMap<>();
        }
        return result.getData();
    }

    @Override
    public SysStudentVo getStudentById(Long id) {
        // 查询学员信息
        SysStudent sysStudent = sysStudentMapper.selectById(id);
        if (sysStudent == null) {
            return null;
        }
        // 获取用户信息
        AppUserInfoVo userVo = checkAndGetByUserId(sysStudent.getUserId());
        // 封装返回Vo
        SysStudentVo vo = convertToVo(sysStudent);
        vo.setAge(DateUtil.getAge(vo.getBirthday()));
        // 设置用户信息
        if (userVo != null) {
            vo.setNickName(userVo.getNickName());
            // 手机号脱敏
            vo.setPhone(userVo.getPhoneNumber());
            vo.setHidePhone(hidePhone(userVo.getPhoneNumber()));
            vo.setSex(Integer.valueOf(userVo.getSex()));
        }
        // 手机号脱敏
//        Optional.ofNullable(vo.getPhone1()).ifPresent(p -> vo.setPhone1(hidePhone(p)));
//        Optional.ofNullable(vo.getPhone2()).ifPresent(p -> vo.setPhone2(hidePhone(p)));
//        Optional.ofNullable(vo.getPhone2()).ifPresent(p -> vo.setPhone3(hidePhone(p)));
        // 设置课程顾问
        SysCounselorInfoVo sysCounselorInfo = getSysCounselorInfo(Long.parseLong(vo.getUserId()));
        Optional.ofNullable(sysCounselorInfo).ifPresent(s -> vo.setCourseConsultant(s.getCounselorName()));
        // 设置学员标签列表
        vo.setTags(sysStudentTagService.getStudentTagList(id));
        return vo;
    }

    @Override
    public SysStudentVo getStudentByUserId(Long userId) {
        // 查询学员信息
        SysStudent sysStudent = sysStudentMapper.selectByUserId(userId);
        // 封装返回Vo
        return sysStudent == null ? null : convertToVo(sysStudent);
    }

    @Override
    public List<SysStudentItemVo> getStudentsByIdList(List<Long> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return Collections.emptyList();
        }
        // 查询学员列表
        List<SysStudentItemVo> list = sysStudentMapper.getStudentsByIdList(idList);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        // 如果查询结果数量比入参少，warn提示
        if (list.size() != idList.size()) {
            List<Long> resultIds = list.stream().map(l -> Long.valueOf(l.getId())).collect(Collectors.toList());
            List<Long> missIds = idList.stream().filter(id -> !resultIds.contains(id)).collect(Collectors.toList());
            log.warn("can not find all of student by id list, in idList = {}, miss idList = {}", idList, missIds);
        }
        list.forEach(vo -> {
            vo.setAge(DateUtil.getAge(vo.getBirthday()));
            // 课程顾问
            vo.setCourseConsultant(getUsername(vo.getCounselorId()));
        });
        return list;
    }

    @Override
    public String getStudentPhone(Long id) {
        String phone = sysStudentMapper.getPhoneById(id);
        if (StringUtils.isEmpty(phone)) {
            throw new CgzdBaseException(1, "未查询到学员手机号");
        }
        return phone;
    }

    @Override
    public void checkIdExists(String id) {
        if (StringUtils.isEmpty(id)) {
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_UPDATE_MISS_ID);
        }
        if (sysStudentMapper.count(Long.valueOf(id)) <= 0) {
            log.warn("find no student by id, id = {}", id);
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_UNIDENTIFIED_ID);
        }
    }

    private String getUsername(Long userId) {
        if (userId == null) {
            return null;
        }
        List<SysUserDictVo> usernames = getUsernames(Collections.singletonList(userId));
        if (CollectionUtils.isEmpty(usernames)) {
            return null;
        }
        return usernames.stream().filter(s -> userId.equals(s.getUserId())).map(SysUserDictVo::getUserName).findAny().orElse(null);
    }

    private List<SysUserDictVo> getUsernames(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        BaseResponse<List<SysUserDictVo>> result = accountService.getUsernames(userIds);
        log.info("查询用户姓名：parameter = {}, result = {}", userIds, JSONObject.toJSONString(result));
        if (result != null && result.getCode() == CodeCons.SUCCESS_CODE) {
            if (CollectionUtils.isEmpty(result.getData())) {
                return Collections.emptyList();
            }
            return result.getData();
        }
        throw new CgzdBaseException(CodeCons.ERROR_CODE, "查询顾问姓名失败");
    }

    private AppUserInfoVo checkAndGetByUserId(Long id) {
        BaseResponse<List<AppUserInfoVo>> userList = accountService.findAppUserInfoByUserIdList(Collections.singletonList(id));
        if (userList == null || CollectionUtils.isEmpty(userList.getData())) {
            log.warn("search app_user_info by userId failed，userId = {}", id);
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_UNIDENTIFIED_USER_ID);
        }
        return userList.getData().get(0);
    }

    private SysStudent convertToInsertObj(Long id, CustomerInfoVO customer) {
        LocalDateTime now = LocalDateTime.now();
        // 封装基础信息
        SysStudent.SysStudentBuilder builder = SysStudent.builder().id(uniqueService.getSnowKey()).userId(id)
                .isActive(Boolean.TRUE)   // 是否学员
                .status(studentStatus.Learning.code) // 在读学员
                .firstOrderTime(now)  // 首单时间
                .createUser(1L).createTime(now).updateUser(1L).updateTime(now).isDel(Boolean.FALSE);  // TODO 用户
        // 封装潜客信息
        if (customer != null) {
            builder.customerId(Long.valueOf(customer.getId()))
                    .fullName(getString(customer.getFullName()))
                    .weChat(getString(customer.getWeChat()))
                    .qq(getString(customer.getQq()))
                    .cardType(customer.getCardType())
                    .cardId(getString(customer.getCardId()))
                    .birthday(DateUtil.toLocalDate(customer.getBirthday()))
                    .provinceCode(getString(customer.getProvince()))
                    .cityCode(getString(customer.getCity()))
                    .countyCode(getString(customer.getCounty()))
                    .highestEducation(getInteger(customer.getHighestEducation()))
                    .graduateSchool(getString(customer.getGraduateSchool()))
                    .educationType(getInteger(customer.getEducationType()))
                    .graduateTime(DateUtil.toLocalDate(customer.getGraduateTime()))
                    .major(getString(customer.getMajor()))
                    .channelId(StringUtils.isNotBlank(customer.getChannelId()) ? Long.parseLong(customer.getChannelId()) : 0)
                    .phone1(getString(customer.getPhone()))
                    .phone2(getString(customer.getPhone2()))
                    .phone3(getString(customer.getPhone3()))
                    .counselorId(StringUtils.isNotBlank(customer.getCounselorId()) ? Long.parseLong(customer.getCounselorId()) : 0)
                    .remark(customer.getRemark());
            // 联系人信息
            List<CustomerLinkmanVO> linkmanList = customer.getLinkmanList();
            if (!CollectionUtils.isEmpty(linkmanList)) {
                CustomerLinkmanVO linkman1 = linkmanList.get(0);
                builder.emergencyContactName1(linkman1.getFullName())
                        .emergencyContactRelation1(linkman1.getRelation())
                        .emergencyContactPhone1(linkman1.getPhone());
                if (linkmanList.size() > 1) {
                    CustomerLinkmanVO linkman2 = linkmanList.get(1);
                    builder.emergencyContactName2(linkman2.getFullName())
                            .emergencyContactRelation2(linkman2.getRelation())
                            .emergencyContactPhone2(linkman2.getPhone());
                }
            }
        }
        return builder.build();

    }

    private SysStudentVo convertToVo(SysStudent student) {
        // 设置学员信息
        SysStudentVo vo = new SysStudentVo();
        BeanUtils.copyBeanProp(vo, student);
        vo.setId(String.valueOf(student.getId()));
        vo.setUserId(String.valueOf(student.getUserId()));
        vo.setCustomerId(student.getCustomerId() == null ? StringUtils.EMPTY : String.valueOf(student.getCustomerId()));
        vo.setCustomerId(student.getCreateUser() == null ? StringUtils.EMPTY : String.valueOf(student.getCreateUser()));
        vo.setCustomerId(student.getUpdateUser() == null ? StringUtils.EMPTY : String.valueOf(student.getUpdateUser()));
        vo.setCourseConsultant(getUsername(vo.getCounselorId()));
        return vo;
    }

    private SysStudent transferToUpdateObj(SysStudentDto dto) {
        SysStudent sysStudent = new SysStudent();
        BeanUtils.copyBeanProp(sysStudent, dto);
        sysStudent.setId(Long.valueOf(dto.getId()));
        sysStudent.setUpdateUser(1L); //TODO 用户
        sysStudent.setUpdateTime(LocalDateTime.now());
        return sysStudent;
    }

    private String getString(String s) {
        return s == null ? StringUtils.EMPTY : s;
    }

    private Integer getInteger(Integer i) {
        return i == null ? 0 : i;
    }

    private Long getLong(Long i) {
        return i == null ? 0L : i;
    }

    /**
     * 脱敏手机号
     *
     * @param phone
     * @return
     */
    public String hidePhone(String phone) {
        return phone.replaceAll("(\\d{3})\\d*(\\d{4})", "$1****$2");
    }

    enum studentStatus {
        // 报名课程支付成功后，学员修改为在读学员。
        Learning(1, "在读学员"),
        // 退费、课程失效时触发检查学员如果没有任何在有效期内的课程，学员转为历史学员。
        History(2, "历史学员"),
        ;

        private Integer code;

        private String name;

        studentStatus(Integer code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    /**
     * 修改学员真是名称和证件号码
     *
     * @param dto
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse updateStudentNameAndCard(SysStudentNameCardDto dto) {
        List<AppUserInfo> appUserInfoByUserIdList = appUserInfoMapper.findAppUserInfoByUserIdList(Lists.newArrayList(Long.parseLong(dto.getUserId())));
        if (null == appUserInfoByUserIdList || appUserInfoByUserIdList.size() == 0) {
            return BaseResponse.error(CodeConsEnum.USER_ID_NOT_EXIST.getCode(), CodeConsEnum.USER_ID_NOT_EXIST.getMsg());
        }
        //更新学员的真实姓名
        sysStudentMapper.updateStudentNameOrCard(dto);
        //同时也更新app用户的真实姓名
        AppUserInfo appUserInfo = AppUserInfo.builder().userId(Long.parseLong(dto.getUserId())).fullName(dto.getFullName())
                .build();
        appUserInfoMapper.update(appUserInfo);
        return BaseResponse.success();
    }

    /**
     * 发送通知-筛选学员列表
     *
     * @param phoneOrName 手机号或者姓名
     * @param readFlags   1：已读学员  0：历史学员
     * @return
     */
    @Override
    public BaseResponse<PageInfo<MessageStudentVo>> getStudentList(Integer pageNo, Integer pageSize, String phoneOrName, List<String> readFlags) {
        Integer readFlag = getReadFlag(readFlags);
        PageInfo<MessageStudentVo> pageInfo = PageHelper.startPage(pageNo, pageSize).doSelectPageInfo(
                () -> sysStudentMapper.getStudentList(phoneOrName, readFlag)
                        .forEach(x -> {
                            //姓名+昵称
                            if (StringUtils.isNotEmpty(x.getNickName()) && StringUtils.isNotEmpty(x.getFullName())) {
                                x.setJointName(x.getFullName() + "(" + x.getNickName() + ")");
                            }else if (StringUtils.isNotEmpty(x.getFullName())){
                                x.setJointName(x.getFullName());
                            }
                            //手机号脱敏
                            x.setPhoneNumber(SensitiveInfoUtil.mobilePhone(x.getPhone()));
                        })
        );

        return BaseResponse.success(pageInfo);
    }


    public Integer getReadFlag(List<String> readFlags) {
        if (null == readFlags || readFlags.size() == 0 || readFlags.size() >= 2) {
            return null;
        }
        return Integer.parseInt(readFlags.get(0));
    }


    @Override
    public BaseResponse<List<MessageStudentVo>> getStudentListAll(List<Long> idList) {
        List<MessageStudentVo> list = sysStudentMapper.getStudentListAll(idList);
        return BaseResponse.success(list);
    }

    /**
     * 获取顾问信息
     *
     * @param userId c端用户id
     * @return 顾问信息
     */
    @Override
    public SysCounselorInfoVo getSysCounselorInfo(Long userId) {
        BaseResponse<CounselorInfoVo> counselorInfo = null;
        try {
            counselorInfo = marketFeign.getCounselorInfo(userId);
        } catch (Exception e) {
            log.error("通过userId = [" + userId + "]获取顾问信息发生异常", e);
            return null;
        }

        if (counselorInfo == null) {
            log.info("通过userId = [{}]获取顾问信息为空", userId);
            return null;
        }

        CounselorInfoVo counselorInfoData = counselorInfo.getData();
        SysCounselorInfoVo result = new SysCounselorInfoVo();
        if (counselorInfoData != null) {
            log.info("获取顾问信息：{}", counselorInfoData);
            result.setCounselorName(counselorInfoData.getCounselorName());
            result.setContactsPhone(counselorInfoData.getPhonenumber());
            result.setEnterpriseWechat(counselorInfoData.getWechat());
            result.setUserId(userId);
            result.setCounselorId(counselorInfoData.getCounselorId());
            result.setWechatQrCode(counselorInfoData.getWechatQrCode());
        } else {
            log.info("获取顾问信息为空");
        }

        return result;
    }

    private Map<Long, SysCounselorInfoVo> getCounselorMap(List<Long> userIds) {
        List<SysCounselorInfoVo> sysCounselorInfos = getSysCounselorInfos(userIds);
        return sysCounselorInfos.stream().collect(Collectors.toMap(SysCounselorInfoVo::getUserId, s -> s));
    }

    private List<SysCounselorInfoVo> getSysCounselorInfos(List<Long> userIds) {
         final String methodName = "通过appUserId批量获得顾问信息";
        if (CollectionUtils.isEmpty(userIds)) {
               log.warn("[{}] [结束] [参数为空]", methodName);
            return Collections.emptyList();
        }
        // 查询顾问信息
        List<CounselorInfoVo> counselorInfoVos = null;
        try {
               log.info("[{}] [请求参数] [userIds:{}]", methodName,JSONUtil.toJsonStr(userIds));
            //这里进行异常捕获是为了在查询不到顾问的情况下，界面也能正常显示，不提示错误信息
            counselorInfoVos = ResultUtil.feignResult(marketFeign::getCounselorInfos, userIds, "查询顾问信息");
        } catch (Exception e) {
            log.info("调用market服务异常");
            String errorMsg = format("[%s] [调用market服务异常] [异常] [userIds:%s]", methodName, JSONUtil.toJsonStr(userIds));
            log.error(errorMsg, e);
        }
        if (CollectionUtils.isEmpty(counselorInfoVos)) {
            log.warn("[{}] [结束] [结果为空] [userIds:{}]", methodName,JSONUtil.toJsonStr(userIds));
            return Collections.emptyList();
        }
        List<SysCounselorInfoVo> collect = counselorInfoVos.stream().map(s -> {
            SysCounselorInfoVo result = new SysCounselorInfoVo();
            result.setUserId(s.getUserId());
            result.setCounselorId(s.getCounselorId());
            result.setCounselorName(s.getCounselorName());
            return result;
        }).collect(Collectors.toList());
             log.info("[{}] [完成] [结果数量:{}] [userIds:{}]", methodName,collect.size(),JSONUtil.toJsonStr(userIds));
        return collect;
    }
}
