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
    private Long id;

    /**
     * 评价id
     */
    private Long projectCommentId;

    /**
     * 标签id
     */
    private Long tagId;


    private static final long serialVersionUID = 1L;

}
