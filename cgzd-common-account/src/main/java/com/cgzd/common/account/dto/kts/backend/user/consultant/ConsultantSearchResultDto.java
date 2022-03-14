package com.cgzd.common.account.dto.kts.backend.user.consultant;

import com.cgzd.common.account.dto.kts.backend.user.PersonalSearchBaseResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import lombok.Data;

/**
 * 家长
 * @author wangnan
 * @create 2022/2/10
 */
@Data
public class ConsultantSearchResultDto extends PersonalSearchBaseResultDto {
    //学生信息
    private StudentSearchResultDto studentInfo;
    //学员与家长的关系
    private String relation;
}
