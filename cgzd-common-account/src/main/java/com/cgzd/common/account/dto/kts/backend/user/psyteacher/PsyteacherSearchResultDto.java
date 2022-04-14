package com.cgzd.common.account.dto.kts.backend.user.psyteacher;

import com.cgzd.common.account.dto.kts.backend.user.FillPersonalSchoolAboutName;
import com.cgzd.common.account.dto.kts.backend.user.PersonalSearchBaseResultDto;
import lombok.Data;

import java.util.List;

/**
 * 心理老师列表
 * @author wangnan
 * @create 2022/2/10
 */
@Data
public class PsyteacherSearchResultDto extends PersonalSearchBaseResultDto  implements FillPersonalSchoolAboutName {
    //学校id
    private Integer schoolsId;
    //学校
    private String schoolsName;
    //班级
    private String classesName;
    //年级
    private String gradesName;
}
