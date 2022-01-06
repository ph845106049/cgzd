package com.cgzd.common.account.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayAddStudentDto implements Serializable {

    private static final long serialVersionUID = -2259043797048662033L;

    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId ;

    /**
     * 学习有效期
     */

    @NotNull(message = "学习有效期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date studyEndTime ;
}
