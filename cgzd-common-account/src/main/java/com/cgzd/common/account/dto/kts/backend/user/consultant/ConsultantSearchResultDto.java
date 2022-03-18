package com.cgzd.common.account.dto.kts.backend.user.consultant;

import com.cgzd.common.account.dto.kts.backend.user.PersonalSearchBaseResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 咨询师列表
 * @author wangnan
 * @create 2022/2/10
 */
@Data
public class ConsultantSearchResultDto extends PersonalSearchBaseResultDto {
    //登录账号
    private String loginName;
    //机构名称
    private String orgName;
    //擅长领域
    List<String> skillNames;
    //生日
    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;
}
