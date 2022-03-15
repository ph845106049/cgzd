package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherUpdateParam;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/14
 */
public interface KtsUserDataService {

    List<KtsUserDataBaseInfoVo> getUserDataBaseInfoListByUuids(Collection<Integer> uuids);

    KtsUserData getUserDataByUuid(Integer userDataId);

    KtsUserDataBaseInfoVo getUserDataByUserId(Integer userId,String source);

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


}
