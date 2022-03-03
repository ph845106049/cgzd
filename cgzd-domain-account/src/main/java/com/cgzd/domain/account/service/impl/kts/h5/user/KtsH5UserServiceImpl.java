package com.cgzd.domain.account.service.impl.kts.h5.user;

import cn.hutool.json.JSONUtil;
import com.alibaba.druid.util.StringUtils;
import com.cgzd.common.account.dto.kts.h5.UserCardSuperviseDuration;
import com.cgzd.common.account.dto.kts.h5.UserCardTrain;
import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.enums.kts.CommonErrorEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.domain.account.mapper.kts.KtsH5UserMapper;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author dlkang
 * @create 2022/3/3 14:42
 * @description
 */
@Service
@Slf4j
public class KtsH5UserServiceImpl implements KtsH5UserService {


    @Autowired
    private KtsH5UserMapper ktsH5UserMapper;

    /**
     * 通过userId、userSource获取用户详情
     *
     * @param userId     用户id
     * @param userSource 用户类型
     * @return
     */
    @Override
    public UserDetailCard userDetail(Long userId, String userSource) {

        //咨询师，心理老师，督导关联查询名片表数据
        boolean cardFlag = userSource.equals(KtsSourceEnum.CONSULTANT.getName())
                || userSource.equals(KtsSourceEnum.PSY_TEACHER.getName())
                || userSource.equals(KtsSourceEnum.SUPERVISE.getName());

        UserDetailCard userDetailCard = ktsH5UserMapper.userDetail(userId, userSource, cardFlag);

        if (Objects.isNull(userDetailCard)) {
            log.error("KtsH5UserServiceImpl-userDetail,params[userId:{},userSource:{}]未查询到数据", userId, userSource);
            throw new CgzdBaseException(CommonErrorEnum.USER_NOT_FOUND.getCode(), CommonErrorEnum.USER_NOT_FOUND.getMsg());
        }
        userDetailCard.setHas_card(cardFlag);

        //对象转换
        userDetailCard.setSupervise_duration(StringUtils.isEmpty(userDetailCard.getSuperviseDurationStr()) ? null : JSONUtil.toBean(userDetailCard.getSuperviseDurationStr(), UserCardSuperviseDuration.class));
        userDetailCard.setTrain(StringUtils.isEmpty(userDetailCard.getTrainStr()) ? null : JSONUtil.toList(userDetailCard.getTrainStr(), UserCardTrain.class));
        userDetailCard.setNatural(StringUtils.isEmpty(userDetailCard.getNaturalStr()) ? null : JSONUtil.toList(userDetailCard.getNaturalStr(), String.class));
        userDetailCard.setSkill_labels(StringUtils.isEmpty(userDetailCard.getSkillLabelsStr()) ? null : JSONUtil.toList(userDetailCard.getSkillLabelsStr(), String.class));
        userDetailCard.setSkills(StringUtils.isEmpty(userDetailCard.getSkillsStr()) ? null : JSONUtil.toList(userDetailCard.getSkillsStr(), String.class));
        userDetailCard.setCustom_professional_title(StringUtils.isEmpty(userDetailCard.getCustomProfessionalTitleStr()) ? null : JSONUtil.toList(userDetailCard.getCustomProfessionalTitleStr(), String.class));
        userDetailCard.setProfessional_title(StringUtils.isEmpty(userDetailCard.getProfessionalTitleStr()) ? null : JSONUtil.toList(userDetailCard.getProfessionalTitleStr(), String.class));

        return userDetailCard;
    }
}
