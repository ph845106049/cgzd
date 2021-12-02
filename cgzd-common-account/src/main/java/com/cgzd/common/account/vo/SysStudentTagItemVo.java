package com.cgzd.common.account.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysStudentTagItemVo implements Serializable {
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
     * 标签名称
     */
    private String tagName;

    private static final long serialVersionUID = 1L;

}
