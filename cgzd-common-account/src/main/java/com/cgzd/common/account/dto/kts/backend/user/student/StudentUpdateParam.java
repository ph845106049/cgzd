package com.cgzd.common.account.dto.kts.backend.user.student;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class StudentUpdateParam  extends  StudentAddParam{
    @NotNull(message = "uuid不能为空")
    private Integer uuid;

}
