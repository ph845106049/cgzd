package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.kts.backend.user.PersonalSearchBaseResultDto;
import com.cgzd.common.account.dto.kts.backend.user.SearchBaseParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchResultDto;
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
    List<StudentSearchResultDto> searchStudentUserDataWithUsers(StudentSearchParam studentSearchParam);

    List<StudentSearchResultDto> searchStudentUserDataWithUsersAndHasDepts(StudentSearchParam studentSearchParam);

    /**
     * @description: 通过手机号查询header参数
     * @author cgzd
     * @date 2022/3/7 15:37
     * @version 1.0
     */
    AppUserInfoVo selectByPhone(AppUserInfoDto dto);

    List<KtsUsers> selectByPhoneAndStatus(@Param("phone") String phone);

    /**
     * 人员基本信息查询
     *
     * @param searchBaseParam
     * @return
     */
    List<PersonalSearchBaseResultDto> searchBaseUserDataWithUsers(SearchBaseParam searchBaseParam);

    /**
     * 家长列表查询
     *
     * @param searchBaseParam
     * @return
     */
    List<PersonalSearchBaseResultDto> searchParentBaseDataWithUsers(SearchBaseParam searchBaseParam);

    List<TeacherSearchResultDto> searchTeacherUserDataWithUsers(TeacherSearchParam teacherSearchParam);

    List<TeacherSearchResultDto> searchTeacherUserDataWithUsersAndHasDepts(TeacherSearchParam teacherSearchParam);

    /**
     * 咨询师列表查询
     * @param consultantSearchParam
     * @return
     */
    List<ConsultantSearchResultDto> searchConsultantUserDataWithUsers(ConsultantSearchParam consultantSearchParam);

    List<PsyteacherSearchResultDto> searchPsyteacherUserDataWithUsersAndHasDepts(PsyteacherSearchParam searchParam);
    List<PsyteacherSearchResultDto> searchPsyteacherUserDataWithUsers(PsyteacherSearchParam psyteacherSearchParam);

}
