package com.cgzd.domain.account.service.impl.kts.backend.user;

import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.exception.KtsRepeatException;
import com.cgzd.domain.account.exception.RepeatException;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.EntityUtil;

import javax.annotation.Resource;

/**
 * @author wangnan
 * @create 2022/3/24
 */
public class BackendUserSupport {
    @Resource
    protected KtsUsersMapper ktsUsersMapper;
    @Resource
    protected KtsUserDataMapper ktsUserDataMapper;
    @Resource
    protected KtsUserService ktsUserService;
    @Resource
    protected KtsUserDataService userDataService;

    /**
     * 获得手机号与uuid对应的User信息
     * @param uuid
     * @param phone
     * @return
     */
    public KtsUsers getUserInfoOfUuidWithPhone(Integer uuid,String phone){
        KtsUsers ktsUsers = ktsUserService.getUsersByPhone(phone);
        if (ktsUsers == null) {
            return null;
        }
        KtsUserData ktsUserData = userDataService.getUserDataByUserIdWithSource(uuid);
        if (ktsUsers.getId().intValue()!=ktsUserData.getUserId().intValue()) {
            return ktsUsers;
        }
        return null;
    }
    /**
     *
     * @param phone
     * @param fetchExist
     * @return
     */
    public Integer createUserForUserData(String phone, boolean fetchExist) {
        KtsUsers usersByPhone = ktsUserService.getUsersByPhone(phone);

        if (usersByPhone != null) {
            if (fetchExist) {
                Integer id = usersByPhone.getId();
                return id;
            } else {
                //异常
                KtsRepeatException e = new KtsRepeatException("手机号已存在");
                e.setExtMsg(phone);
                throw e;
            }
        }

        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(phone);
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        Integer id = ktsUsers.getId();
        return id;
    }

    /**
     * 判断当前source下userid是否存在
     * @param userId
     * @param source
     * @return  true  存在
     */
    public boolean isExistUserDataByUserIdWithSource(Integer userId, String source) {
        KtsUserData userData = userDataService.getUserDataByUserIdWithSource(userId, source);
        return userData != null;
    }
}
