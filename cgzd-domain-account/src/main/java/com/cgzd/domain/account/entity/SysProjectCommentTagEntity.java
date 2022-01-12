package com.cgzd.domain.account.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysProjectCommentTagEntity implements Serializable {
    /**
     * ID
     */
    private String id;

    /**
     * 评价id
     */
    private String projectCommentId;

    /**
     * 标签id
     */
    private String commentTagId;


    private static final long serialVersionUID = 1L;

}
