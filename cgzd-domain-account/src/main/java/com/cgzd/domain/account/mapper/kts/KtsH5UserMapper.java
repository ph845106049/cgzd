package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.kts.h5.UserDataEditReq;
import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyContact;
import com.cgzd.common.account.dto.kts.h5.UserEmergencyContactDto;
import com.cgzd.domain.account.entity.kts.KtsUserEmergency;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author dlkang
 * @create 2022/3/3 14:49
 * @description
 */
@Mapper
public interface KtsH5UserMapper {

    /**
     * 通过userId、userSource获取用户详情
     *
     * @param userId   用户id
     * @param cardFlag 是否包含名片
     * @return
     */
    UserDetailCard  userDetail(@Param("uuid") String userId, @Param("cardFlag") boolean cardFlag);


    /**
     * 获取用户source
     * @param uuid
     * @return
     */
    String userSource(@Param("uuid") String uuid);

    /**
     * 更新userData信息
     * @param userDataEditReq
     */
    void userDataEdit(UserDataEditReq userDataEditReq);


    /**
     * 更新userCard信息
     * @param userDataEditReq
     */
    void userCardEdit(UserDataEditReq userDataEditReq);


    /**
     * 获取紧急联系人
     * @param uuid
     * @return
     */
    KtsUserEmergency queryEmergencyContact(@Param("uuid") Integer uuid);
}
