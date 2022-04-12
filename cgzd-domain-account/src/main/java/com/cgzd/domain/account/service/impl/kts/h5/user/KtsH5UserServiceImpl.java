package com.cgzd.domain.account.service.impl.kts.h5.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.h5.UserCardSuperviseDuration;
import com.cgzd.common.account.dto.kts.h5.UserCardTrain;
import com.cgzd.common.account.dto.kts.h5.UserDataEditReq;
import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyContact;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyInfo;
import com.cgzd.common.account.enums.kts.CommonErrorEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsUserCards;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserEmergency;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsH5UserMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserCardsService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import com.cgzd.domain.account.util.Commons;
import com.cgzd.domain.account.util.JacksonUtils;
import com.cgzd.domain.account.util.kts.ConsultantUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * @author dlkang
 * @create 2022/3/3 14:42
 * @description
 */
@Service
@Slf4j
public class KtsH5UserServiceImpl implements KtsH5UserService {


    @Resource
    private KtsH5UserMapper ktsH5UserMapper;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private KtsUserService ktsUserService;
    @Resource
    private KtsDeptComponent ktsDeptComponent;
    @Resource
    private KtsRegionComponent ktsRegionComponent;
    @Resource
    private KtsUserCardsService userCardsService;

    /**
     * 通过userId、userSource获取用户详情
     *
     * @param uuid       uuid
     * @param userSource 用户类型
     * @return
     */
    @Override
    public UserDetailCard userDetail(String uuid, String userSource) {
         final String methodName = "H5获得用户详情";
        String defaultAvatar = userDataService.getDefaultAvatar();
        //咨询师，心理老师，督导关联查询名片表数据
        boolean cardFlag = hasCard(userSource);

        UserDetailCard userDetailCard = ktsH5UserMapper.userDetail(uuid, cardFlag);
        if (userDetailCard == null) {
               log.warn("[{}] [结束] [没有找到用户信息] [uuid:{}] [cardFlag:{}]", methodName,uuid, cardFlag);
            return new UserDetailCard();
        }
          log.info("[{}] [uuid:{}] [userSource:{}]  [userDetailCard:{}]",
                  methodName,JSONUtil.toJsonStr(userDetailCard),uuid,userSource,JSONUtil.toJsonStr(userDetailCard));
        String realname = userDetailCard.getRealname();
        userDetailCard.setHas_card(cardFlag);
        ktsDeptComponent.fillPersonalSchoolAboutName(Lists.newArrayList(userDetailCard));
        String dept_name = Optional.ofNullable(userDetailCard.getGradesName()).orElse("") + Optional.ofNullable(userDetailCard.getClassesName()).orElse("");
        userDetailCard.setDept_name(dept_name);
        //对象转换
        extractUserDetailObj(userDetailCard);

        if (StringUtils.isEmpty(userDetailCard.getAvatar())) {
            userDetailCard.setAvatar(defaultAvatar);
               log.info("[{}] [无用户头像] [采用默认头像] [uuid:{}] [realname:{}] [userSource:{}]",
                       methodName,uuid,realname,userSource);
        }

        return userDetailCard;
    }

    /**
     * 是否存在名片
     *
     * @param userSource
     * @return
     */
    private boolean hasCard(String userSource) {
        boolean cardFlag = userSource.equals(KtsSourceEnum.CONSULTANT.getName())
                || userSource.equals(KtsSourceEnum.PSY_TEACHER.getName())
                || userSource.equals(KtsSourceEnum.SUPERVISE.getName());
        return cardFlag;
    }

    /**
     * 通过uuid获取用户详情
     *
     * @param uuid uuid
     * @return
     */
    @Override
    public UserDetailCard userDetail(String uuid) {

        UserDetailCard userDetailCard = ktsH5UserMapper.userDetail(uuid, true);
        if (Objects.isNull(userDetailCard)) {
            log.error("KtsH5UserServiceImpl-userDetail,params[uuid:{}]未查询到数据", uuid);
            throw new CgzdBaseException(CommonErrorEnum.USER_NOT_FOUND.getCode(), CommonErrorEnum.USER_NOT_FOUND.getMsg());
        }

        userDetailCard.setHas_card(
                userDetailCard.getSource().equals(KtsSourceEnum.CONSULTANT.getName())
                || userDetailCard.getSource().equals(KtsSourceEnum.PSY_TEACHER.getName())
                || userDetailCard.getSource().equals(KtsSourceEnum.SUPERVISE.getName()));

        ktsDeptComponent.fillPersonalSchoolAboutName(Lists.newArrayList(userDetailCard));
        String dept_name = Optional.ofNullable(userDetailCard.getGradesName()).orElse("") + Optional.ofNullable(userDetailCard.getClassesName()).orElse("");
        userDetailCard.setDept_name(dept_name);
        //对象转换
        extractUserDetailObj(userDetailCard);

        return userDetailCard;
    }
    /**
     * 对象转换,前端需要对象
     *
     * @param userDetailCard
     */
    private void extractUserDetailObj(UserDetailCard userDetailCard) {
        // 督导时长Ob
        String superviseDurationStr = userDetailCard.getSuperviseDurationStr();
        if (StringUtils.isNotEmpty(superviseDurationStr)) {
            userDetailCard.setSupervise_duration(JacksonUtils.toBean(superviseDurationStr, UserCardSuperviseDuration.class));
        }
        // 培训信息
        String trainStr = userDetailCard.getTrainStr();
        if (StringUtils.isNotEmpty(trainStr)) {
            userDetailCard.setTrain(JacksonUtils.toBean(trainStr,  new TypeReference<List<UserCardTrain>>(){}));
        }
        //资质图片地址
        String naturalStr = userDetailCard.getNaturalStr();
        if (StringUtils.isNotEmpty(naturalStr)) {
            userDetailCard.setNatural( JSONUtil.toList(naturalStr, String.class));
        }
        // 专业职称
        String skillLabelsStr = userDetailCard.getSkillLabelsStr();
        if (StringUtils.isNotEmpty(skillLabelsStr)){
            userDetailCard.setSkill_labels(JSONUtil.toList(skillLabelsStr, String.class));
        }
        // 专业技能
        String skillsStr = userDetailCard.getSkillsStr();
        if (StringUtils.isNotEmpty(skillsStr)) {
            userDetailCard.setSkills( JSONUtil.toList(skillsStr, String.class));
        }
        // 自定义职称
        String customProfessionalTitleStr = userDetailCard.getCustomProfessionalTitleStr();
        if (StringUtils.isNotEmpty(customProfessionalTitleStr)) {
            userDetailCard.setCustom_professional_title( JSONUtil.toList(customProfessionalTitleStr, String.class));
        }
        //专业职称
        String professionalTitleStr = userDetailCard.getProfessionalTitleStr();
        if (StringUtils.isNotEmpty(professionalTitleStr)) {
            userDetailCard.setProfessional_title( JSONUtil.toList(professionalTitleStr, String.class));
        }
    }

    private void fillRegionInfo(UserDataEditReq ktsUserData) {
         final String methodName = "填充个人信息区域信息";
        String uuid = ktsUserData.getUuid();
        String region_code = ktsUserData.getRegion_code();
        Integer regionCode = NumberUtils.toInt(region_code);
        KtsRegionComponent.KtsRegionsItemInfo itemInfo = ktsRegionComponent.getRegionsInfoByCode(regionCode);
        if (Objects.isNull(itemInfo)) {
            log.warn("[{}] [结束] [没有获得区域信息] [region_code:{}] [uuid:{}] [ktsUserData:{}]", methodName, region_code, uuid,JSONUtil.toJsonStr(ktsUserData));
            return ;
        }
        String treeName = itemInfo.getTreeName();
        String treePath = itemInfo.getTreePath();
            ktsUserData.setRegionTreePath(treePath);
            ktsUserData.setRegionTreeName(treeName);
        log.info("[{}] [完成] [treeName:{}] [treePath:{}] [region_code:{}] [uuid:{}] [ktsUserData:{}]",
                methodName, treeName,treePath,region_code, uuid,JSONUtil.toJsonStr(ktsUserData));


    }
    /**
     * 用户信息修改
     *
     * @param userDataEditReq
     */
    @KtsTransactional
    @Override
    public void userEdit(UserDataEditReq userDataEditReq) {
         final String methodName = "编辑个人信息";
        //更新用户信息
        if(Commons.isAnyNotEmpty(
                userDataEditReq.getRealname(),
                userDataEditReq.getSex(),
                userDataEditReq.getAge(),
                userDataEditReq.getRegion_code(),
                userDataEditReq.getAddress(),
                userDataEditReq.getAvatar()
                )){
            fillRegionInfo(userDataEditReq);
            ktsH5UserMapper.userDataEdit(userDataEditReq);
               log.info("[{}] [更新个人基本信息] [userDataEditReq:{}]", methodName,JSONUtil.toJsonStr(userDataEditReq));
        }

        String uuid = userDataEditReq.getUuid();
        String source = ktsH5UserMapper.userSource(userDataEditReq.getUuid());

        if (hasCard(source)) {
            //更新卡片信息
            //上传的资质图片地址集合
            setterJsonArray(userDataEditReq::getNatural, userDataEditReq::setNaturalStr);
            //专业技能
            setterJsonArray(userDataEditReq::getSkills, userDataEditReq::setSkillsStr);
            //专业职称
            setterJsonArray(userDataEditReq::getProfessional_title, userDataEditReq::setProfessionalTitleStr);
            //自定义职称
            setterJsonArray(userDataEditReq::getCustom_professional_title, userDataEditReq::setCustomProfessionalTitleStr);
            //培训信息
            setterJsonArray(userDataEditReq::getTrain, userDataEditReq::setTrainStr);
            //督导时长
            if (Objects.nonNull(userDataEditReq.getSupervise_duration())) {
                String superviseDurationStr = JSONUtil.toJsonStr(userDataEditReq.getSupervise_duration());
                userDataEditReq.setSuperviseDurationStr(superviseDurationStr);
            }
            //-----------------计算资料完成率
            //需要填写总数
            userDataEditReq.setCompleteRate(consultantCompleteRate(userDataEditReq, source));

            ktsH5UserMapper.userCardEdit(userDataEditReq);
            log.info("[{}] [完成] [更新userCard表数据]  [source:{}] [uuid:{}] [userDataEditReq:{}]",
                    methodName, source, uuid, JSONUtil.toJsonStr(userDataEditReq));
        } else {
            log.warn("[{}] [结束] [不更新userCard表数据] [source类型不在支持范围内] [source:{}] [uuid:{}]", methodName, source, uuid);
        }

    }

    private void setterJsonArray(Supplier<Collection<?>> getter,Consumer<String> setter) {
        Collection<?> collection = getter.get();
        if (Objects.nonNull(collection)) {
            List<?> list = collection.stream().filter(item -> {
                //如果是字符串,过滤掉空字符串
                if (String.class.isAssignableFrom(item.getClass())) {
                    return StringUtils.isNotEmpty((String) item);
                }
                return true;
            }).collect(Collectors.toList());
            String jsonStrArray = JacksonUtils.toJSONString(list);
            setter.accept(jsonStrArray);
        }
    }

    /**
     * 咨询师计算资料填写完成率
     *
     * @param userDataEditReq
     * @param source
     * @return
     */
    private int consultantCompleteRate(UserDataEditReq userDataEditReq, String source) {
        String uuid = userDataEditReq.getUuid();
        Integer uuidInt = NumberUtils.toInt(uuid);
        KtsUserCards userCards = userCardsService.getKtsUserCardsById(uuidInt);
       // KtsUserData ktsUserData = userDataService.getUserDataByUserId(uuidInt);
        //  String realname = userDataEditReq.getRealname();
//        if (Objects.nonNull(ktsUserData)) {
//            realname = StringUtils.defaultIfEmpty(realname, ktsUserData.getRealname());
//        }
        String professionalTitleStr = userDataEditReq.getProfessionalTitleStr();
        String summary = userDataEditReq.getSummary();
        String skillsStr = userDataEditReq.getSkillsStr();
        String superviseDurationStr = userDataEditReq.getSuperviseDurationStr();
        String message = userDataEditReq.getMessage();
        String naturalStr = userDataEditReq.getNaturalStr();
        String education = userDataEditReq.getEducation();
        String trainStr = userDataEditReq.getTrainStr();
        if (Objects.nonNull(userCards)) {
            professionalTitleStr = StringUtils.defaultIfEmpty(professionalTitleStr, userCards.getProfessionalTitle());
            summary = StringUtils.defaultIfEmpty(summary, userCards.getSummary());
            skillsStr = StringUtils.defaultIfEmpty(skillsStr, userCards.getSkills());
            superviseDurationStr = StringUtils.defaultIfEmpty(superviseDurationStr, userCards.getSuperviseDuration());
            message = StringUtils.defaultIfEmpty(message, userCards.getMessage());
            naturalStr = StringUtils.defaultIfEmpty(naturalStr, userCards.getNatural());
            education = StringUtils.defaultIfEmpty(education, userCards.getEducation());
            trainStr = StringUtils.defaultIfEmpty(trainStr, userCards.getTrain());
        }
        int rate = ConsultantUtils.consultantCompleteRate( professionalTitleStr, summary, skillsStr, superviseDurationStr,
                message,naturalStr,education, trainStr,source);
        return rate;
    }



    /**
     * 获取紧急联系人
     * 紧急联系人表存在多条记录，根据创建时间倒叙查询第一条记录
     *
     * @param uuid
     * @return
     */
    @Override
    public UserEmergencyContact queryEmergencyContact(String uuid) {
         final String methodName = "查询紧急联系人信息";
        Integer uuidInt = NumberUtils.toInt(uuid);

        final UserEmergencyContact userEmergencyContact = new UserEmergencyContact();
        userEmergencyContact.setUuid(uuid);

        KtsUserEmergency ktsUserEmergency = ktsH5UserMapper.queryEmergencyContact(uuidInt);
           log.info("[{}] [紧急联系人信息] [ktsUserEmergency:{}]", methodName,JSONUtil.toJsonStr(ktsUserEmergency));
        //
        if (!Objects.isNull(ktsUserEmergency) && !StringUtils.isEmpty(ktsUserEmergency.getEmergencyInfo())) {

            //设置备注
            userEmergencyContact.setNote(ktsUserEmergency.getNote());
            //设置联系人json内容
            userEmergencyContact.setEmergencyInfoStr(ktsUserEmergency.getEmergencyInfo());
            String emergencyInfoJson = ktsUserEmergency.getEmergencyInfo();
            //对象
            if (emergencyInfoJson.startsWith("{")) {
                userEmergencyContact.setEmergency_info(
                        new ArrayList<UserEmergencyInfo>() {{
                            add(JSONUtil.toBean(emergencyInfoJson, UserEmergencyInfo.class));
                        }}
                );
            }
            //数组
          else  if (emergencyInfoJson.startsWith("[")) {
                userEmergencyContact.setEmergency_info(JSONUtil.toList(emergencyInfoJson, UserEmergencyInfo.class));
            } else {
                log.warn("[{}] [紧急联系人json信息为空] [ktsUserEmergency:{}]", methodName,JSONUtil.toJsonStr(ktsUserEmergency));
            }
        }

        KtsUserData ktsUserData = userDataService.getUserDataByUserId(uuidInt);

        if (Objects.nonNull(ktsUserData)) {
            Integer userId = ktsUserData.getUserId();
            KtsUsers ktsUsers = ktsUserService.getUserById(userId);
            if (Objects.nonNull(ktsUsers)) {
                userEmergencyContact.setPhone(ktsUsers.getPhone());
            }

            userEmergencyContact.setRealname(ktsUserData.getRealname());
            userEmergencyContact.setAddress(ktsUserData.getAddress());

            if (Objects.nonNull(ktsUserData.getAge())) {
                userEmergencyContact.setAge(ktsUserData.getAge().intValue());
            }
        }
           log.info("[{}] [完成] [uuid:{}] [userEmergencyContact:{}]", methodName,uuid,JSONUtil.toJsonStr(userEmergencyContact));
        return userEmergencyContact;
    }
}
