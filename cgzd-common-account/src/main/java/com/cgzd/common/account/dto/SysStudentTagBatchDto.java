package com.cgzd.common.account.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class SysStudentTagBatchDto implements Serializable {

    /**
     * 学员id
     */
    @NotNull(message = "学员id不能为空")
    private Long studentId;

    /**
     * 标签id
     */
    private List<Long> tagIds;

    private static final long serialVersionUID = 1L;

}
