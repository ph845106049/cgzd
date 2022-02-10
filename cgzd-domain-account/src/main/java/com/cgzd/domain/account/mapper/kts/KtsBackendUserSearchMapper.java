package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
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
}
