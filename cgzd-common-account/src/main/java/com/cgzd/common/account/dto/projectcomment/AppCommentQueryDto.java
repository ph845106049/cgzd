package com.cgzd.common.account.dto.projectcomment;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author zzj
 * @date 2021-12-30 10:14:35
 */
@Data
@NoArgsConstructor
public class AppCommentQueryDto {
    private static final long serialVersionUID = 5363147503205110334L;
    //页数
    private Integer pageNum;

    //每页大小
    private Integer pageSize;

}
