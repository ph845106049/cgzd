package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wangnan
 * @create 2022/2/10
 */
@Mapper
public interface KtsBackendUserSearchMapper {
    /**
     * 查询
     *
     * @param studentSearchParam
     * @return
     */
    List<StudentSearchResultDto> searchUserDataWithUsers(StudentSearchParam studentSearchParam);

    List<StudentSearchResultDto> searchUserDataWithUsersAndHasDepts(StudentSearchParam studentSearchParam);

    /**
     * @description: 通过手机号查询header参数
     * @author cgzd
     * @date 2022/3/7 15:37
     * @version 1.0
     */
    AppUserInfoVo selectByPhone(AppUserInfoDto dto);

    List<KtsUsers> selectByPhoneAndStatus(@Param("phone") Integer phone, @Param("source")Integer source);
}
