package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;

import java.util.Collection;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/14
 */
public interface KtsUserService {

    KtsUsers getUserById(Integer userId);

    List<KtsUsers> getUserByIds(Collection<Integer> userIds);

    List<KtsUsers> getUsersListByPhone(Collection<String> phones);

    KtsUsers getUsersByPhone(String phone);

    int updateUserPhoneByUserId(Integer userId,String phone);

    /**
     *
     * @param userId
     * @param userName
     * @return
     */
    BaseResponse<Boolean> updateUserNameByUserId(Integer userId,String userName);

}
