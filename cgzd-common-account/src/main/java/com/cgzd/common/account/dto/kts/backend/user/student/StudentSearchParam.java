package com.cgzd.common.account.dto.kts.backend.user.student;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.paging.PageBaseParam;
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
public class StudentSearchParam extends PageBaseParam {
    private  List<Integer>  regionList;
    private String keyword;
    //学校
    private Integer schools;
    //年级
    private Integer grades;
    //班级
    private  Integer  classes;
}
