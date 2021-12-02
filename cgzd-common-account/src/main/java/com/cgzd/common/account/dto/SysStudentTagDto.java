package com.cgzd.common.account.dto;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
public class SysStudentTagDto implements Serializable {

    /**
     * 学员id
     */
    @NotNull(message = "学员id不能为空")
    private Long studentId;

    /**
     * 标签id
     */
    @NotNull(message = "标签id不能为空")
    private Long tagId;

    private static final long serialVersionUID = 1L;

}
