package com.cgzd.common.account.dto.kts.backend.user.student;

import com.cgzd.common.account.dto.kts.backend.user.FillPersonalSchoolAboutName;
import com.cgzd.common.account.dto.kts.backend.user.PersonalSearchBaseResultDto;
import lombok.Data;

/**
 * 学生
 * @author wangnan
 * @create 2022/2/10
 */
@Data
public class StudentSearchResultDto  extends PersonalSearchBaseResultDto implements FillPersonalSchoolAboutName {
    //学号
    private String studentNo;
    //学校id
    private Integer schoolsId;
    //学校
    private String schoolsName;
    //班级
    private String classesName;
    //年级
    private String gradesName;
    //班级的备注
    private String  remark;

}
