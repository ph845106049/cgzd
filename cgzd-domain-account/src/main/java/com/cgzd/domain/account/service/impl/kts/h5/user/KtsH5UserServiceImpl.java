package com.cgzd.domain.account.service.impl.kts.h5.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantTrainingBackgroundDto;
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
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.mapper.kts.KtsH5UserMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import com.cgzd.domain.account.util.Commons;
import com.cgzd.domain.account.util.JacksonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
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
    private KtsDeptComponent ktsDeptComponent;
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
            userDataEditReq.setCompleteRate(conculateCompleteRate(userDataEditReq, source));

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
    private int conculateCompleteRate(UserDataEditReq userDataEditReq, String source) {
        int totalCount = 5;
        int fullCount = 0;
        if (StringUtils.isNotEmpty(userDataEditReq.getRealname())) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(userDataEditReq.getProfessionalTitleStr())) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(userDataEditReq.getSummary())) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(userDataEditReq.getSkillsStr())) {
            fullCount++;
        }
        if (source.equals(KtsSourceEnum.SUPERVISE.getName())) {
            //督导
            if (StringUtils.isNotEmpty(userDataEditReq.getSuperviseDurationStr())) {
                fullCount++;
            }
        } else {
            if (StringUtils.isNotEmpty(userDataEditReq.getMessage())) {
                fullCount++;
            }
        }

        return Math.round(fullCount / totalCount) * 100;
    }

    /**
     *
     * @param realname
     * @param professionalTitleStr
     * @param summary
     * @param skillsStr
     * @param superviseDurationStr
     * @param message
     * @param source
     * @return
     */
    private int conculateCompleteRate(String realname ,
                                      String professionalTitleStr,
                                      String summary,
                                      String skillsStr,
                                      String superviseDurationStr,
                                      String message,
                                      String source) {
        int totalCount = 5;
        int fullCount = 0;
        if (StringUtils.isNotEmpty(realname)) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(professionalTitleStr)) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(summary)) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(skillsStr)) {
            fullCount++;
        }
        if (source.equals(KtsSourceEnum.SUPERVISE.getName())) {
            //督导
            if (StringUtils.isNotEmpty(superviseDurationStr)) {
                fullCount++;
            }
        } else {
            if (StringUtils.isNotEmpty(message)) {
                fullCount++;
            }
        }

        return Math.round(fullCount / totalCount) * 100;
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

        UserEmergencyContact userEmergencyContact = ktsH5UserMapper.queryEmergencyContact(uuid);

        if (!Objects.isNull(userEmergencyContact) && !StringUtils.isEmpty(userEmergencyContact.getEmergencyInfoStr())) {
            if (userEmergencyContact.getEmergencyInfoStr().startsWith("{")) {
                userEmergencyContact.setEmergency_info(
                        new ArrayList<UserEmergencyInfo>() {{
                            add(JSONUtil.toBean(userEmergencyContact.getEmergencyInfoStr(), UserEmergencyInfo.class));
                        }}
                );
            }
            if (userEmergencyContact.getEmergencyInfoStr().startsWith("[")) {
                userEmergencyContact.setEmergency_info(JSONUtil.toList(userEmergencyContact.getEmergencyInfoStr(), UserEmergencyInfo.class));
            }
        }

        return userEmergencyContact;
    }
}
