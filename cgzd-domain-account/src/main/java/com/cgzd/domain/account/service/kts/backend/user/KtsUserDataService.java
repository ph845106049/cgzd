package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.feign.user.UserDataSearchParam;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsUserData;

import java.util.Collection;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/14
 */
public interface KtsUserDataService {

    List<KtsUserDataBaseInfoVo> getUserDataBaseInfoListByUuids(Collection<Integer> uuids);
    KtsUserDataBaseInfoVo getUserDataBaseInfoByUuids(Integer uuid);

    KtsUserData getUserDataByUserId(Integer userDataId);
    KtsUserData getUserDataByUserIdWithSource(Integer userId, String source);

    List<KtsUserData> getUserDataByUserIdWithSources(Integer userId, Collection<String> sources);
    KtsUserDataBaseInfoVo getUserDataBaseInfoByUserId(Integer userId, String source);

    KtsUserData getUserDataBaseInfoByIdCardWithSource(String idCard, String source);
    KtsUserData getUserDataBaseInfoByIdCard(String idCard);

    /**
     * 通过uuid获得手机号
     * @param uuid
     * @return
     */
    String getPhoneByUuid(Integer uuid);
    /**
     * 设置状态
     * @param uuid
     * @param status
     * @param source 身份
     * @return
     */
    BaseResponse<Boolean> editStatus(Integer uuid, boolean status,String source);

    /**
     * 批量设置状态
     * @param uuids
     * @param status
     * @param sources 身份
     * @return
     */
    BaseResponse<Boolean> batchEditStatus(Collection<Integer> uuids, boolean status,Collection<String> sources);

    /**
     *
     * @param uuids
     * @param status
     * @param source
     * @return
     */
    BaseResponse<Boolean> batchEditStatus(Collection<Integer> uuids, boolean status,String source);

    /**
     * 获得默认头像链接
     * @return
     */
    String  getDefaultAvatar();

    BaseResponse<PageResult<Integer>> searchUserDataUuidByCondition( UserDataSearchParam searchParam);
}
