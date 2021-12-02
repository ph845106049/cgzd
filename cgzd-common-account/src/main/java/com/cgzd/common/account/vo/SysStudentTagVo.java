package com.cgzd.common.account.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysStudentTagVo implements Serializable {
    /**
     * ID
     */
    private String id;

    /**
     * 学员id
     */
    private String studentId;

    /**
     * 标签id
     */
    private String tagId;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    private Boolean isDel;

    /**
     * 创建人-ID
     */
    private String createUser;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 修改人-ID
     */
    private String updateUser;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    private static final long serialVersionUID = 1L;

}
