package com.cgzd.common.account.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zzj
 * @Version v1.0
 * @ClassName com.cgzd.common.account.vo.AppProjectCommentVo
 * @Date 2021/12/30 13:50
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@NoArgsConstructor
public class AppProjectCommentTagVo {

    private static final long serialVersionUID = 1L;

    // 标签ID
    private String id;

    // 标签名称
    private String name;
}
