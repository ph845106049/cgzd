package com.cgzd.domain.account.service.impl.kts.h5.user;

import cn.hutool.json.JSONUtil;
import com.alibaba.druid.util.StringUtils;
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
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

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

        if (Objects.isNull(userDetailCard)) {
            log.error("KtsH5UserServiceImpl-userDetail,params[uuid:{},userSource:{}]未查询到数据", uuid, userSource);
            throw new CgzdBaseException(CommonErrorEnum.USER_NOT_FOUND.getCode(), CommonErrorEnum.USER_NOT_FOUND.getMsg());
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
        userDetailCard.setHas_card(userDetailCard.getSource().equals(KtsSourceEnum.CONSULTANT.getName())
                || userDetailCard.getSource().equals(KtsSourceEnum.PSY_TEACHER.getName())
                || userDetailCard.getSource().equals(KtsSourceEnum.SUPERVISE.getName()));
        ktsDeptComponent.fillPersonalSchoolAboutName(Lists.newArrayList(userDetailCard));
        String dept_name = Optional.ofNullable(userDetailCard.getGradesName()).orElse("") + Optional.ofNullable(userDetailCard.getClassesName()).orElse("");
        userDetailCard.setDept_name(dept_name);
        //对象转换
        extractUserDetailObj(userDetailCard);

        return userDetailCard;
    }
    private void setter(Supplier<? extends Collection> getter, Consumer<String> setter){
        String defValue = "[]";
        Collection collection = getter.get();
        setter.accept(defValue);
        if (CollectionUtils.isNotEmpty(collection)) {
            setter.accept(JSONUtil.toJsonStr(collection));
        }
    }
    /**
     * 对象转换,前端需要对象
     *
     * @param userDetailCard
     */
    private void extractUserDetailObj(UserDetailCard userDetailCard) {
        userDetailCard.setSupervise_duration(StringUtils.isEmpty(userDetailCard.getSuperviseDurationStr()) ? null : JSONUtil.toBean(userDetailCard.getSuperviseDurationStr(), UserCardSuperviseDuration.class));
        userDetailCard.setTrain(StringUtils.isEmpty(userDetailCard.getTrainStr()) ? null : JSONUtil.toList(userDetailCard.getTrainStr(), UserCardTrain.class));
        userDetailCard.setNatural(StringUtils.isEmpty(userDetailCard.getNaturalStr()) ? null : JSONUtil.toList(userDetailCard.getNaturalStr(), String.class));
        userDetailCard.setSkill_labels(StringUtils.isEmpty(userDetailCard.getSkillLabelsStr()) ? null : JSONUtil.toList(userDetailCard.getSkillLabelsStr(), String.class));
        userDetailCard.setSkills(StringUtils.isEmpty(userDetailCard.getSkillsStr()) ? null : JSONUtil.toList(userDetailCard.getSkillsStr(), String.class));
        userDetailCard.setCustom_professional_title(StringUtils.isEmpty(userDetailCard.getCustomProfessionalTitleStr()) ? null : JSONUtil.toList(userDetailCard.getCustomProfessionalTitleStr(), String.class));
        userDetailCard.setProfessional_title(StringUtils.isEmpty(userDetailCard.getProfessionalTitleStr()) ? null : JSONUtil.toList(userDetailCard.getProfessionalTitleStr(), String.class));
    }


    /**
     * 用户信息修改
     *
     * @param userDataEditReq
     */
    @KtsTransactional
    @Override
    public void userEdit(UserDataEditReq userDataEditReq) {


        //更新用户信息
        ktsH5UserMapper.userDataEdit(userDataEditReq);

        String source = ktsH5UserMapper.userSource(userDataEditReq.getUuid());
        if (hasCard(source)) {
            //更新卡片信息
            userDataEditReq.setNaturalStr(Objects.isNull(userDataEditReq.getNatural()) ? "" : JSONUtil.toJsonStr(userDataEditReq.getNatural()));
            userDataEditReq.setSkillsStr(Objects.isNull(userDataEditReq.getSkills()) ? "" : JSONUtil.toJsonStr(userDataEditReq.getSkills()));
            userDataEditReq.setProfessionalTitleStr(Objects.isNull(userDataEditReq.getProfessional_title()) ? "" : JSONUtil.toJsonStr(userDataEditReq.getProfessional_title()));
            userDataEditReq.setCustomProfessionalTitleStr(Objects.isNull(userDataEditReq.getCustom_professional_title()) ? "" : JSONUtil.toJsonStr(userDataEditReq.getCustom_professional_title()));
            userDataEditReq.setTrainStr(Objects.isNull(userDataEditReq.getTrain()) ? "[]" : JSONUtil.toJsonStr(userDataEditReq.getTrain()));
            userDataEditReq.setSuperviseDurationStr(Objects.isNull(userDataEditReq.getSupervise_duration()) ? "" : JSONUtil.toJsonStr(userDataEditReq.getSupervise_duration()));

            //-----------------计算资料完成率
            //需要填写总数
            userDataEditReq.setCompleteRate(conculateCompleteRate(userDataEditReq, source));

            ktsH5UserMapper.userCardEdit(userDataEditReq);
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
        if (!StringUtils.isEmpty(userDataEditReq.getRealname())) {
            fullCount++;
        }
        if (!StringUtils.isEmpty(userDataEditReq.getProfessionalTitleStr())) {
            fullCount++;
        }
        if (!StringUtils.isEmpty(userDataEditReq.getSummary())) {
            fullCount++;
        }
        if (!StringUtils.isEmpty(userDataEditReq.getSkillsStr())) {
            fullCount++;
        }
        if (source.equals(KtsSourceEnum.SUPERVISE.getName())) {
            //督导
            if (!StringUtils.isEmpty(userDataEditReq.getSuperviseDurationStr())) {
                fullCount++;
            }
        } else {
            if (!StringUtils.isEmpty(userDataEditReq.getMessage())) {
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
