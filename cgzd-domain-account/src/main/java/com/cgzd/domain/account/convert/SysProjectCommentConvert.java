package com.cgzd.domain.account.convert;

import com.cgzd.common.account.vo.SysProjectCommentVo;
import com.cgzd.domain.account.entity.SysProjectCommentEntity;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @Classname AppProjectCommentConvert
 * @Author zzj
 * @Description
 * @Date 2021/12/31 15:56
 */
@Mapper(componentModel = "spring")
public interface SysProjectCommentConvert {

    List<SysProjectCommentVo> convert(List<SysProjectCommentEntity> sysProjectComment);
    SysProjectCommentVo convert(SysProjectCommentEntity sysProjectComment);
}
