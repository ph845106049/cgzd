package com.cgzd.domain.account.entity;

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
public class SysStudentTag implements Serializable {
    /**
     * ID
     */
    private Long id;

    /**
     * 学员id
     */
    private Long studentId;

    /**
     * 标签id
     */
    private Long tagId;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    private Boolean isDel;

    /**
     * 创建人-ID
     */
    private Long createUser;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改人-ID
     */
    private Long updateUser;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    private static final long serialVersionUID = 1L;

}
