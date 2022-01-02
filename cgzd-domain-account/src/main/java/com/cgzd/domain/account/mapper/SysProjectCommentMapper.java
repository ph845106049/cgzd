package com.cgzd.domain.account.mapper;

import com.cgzd.domain.account.entity.SysProjectCommentEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目评价mapper
 *
 * @author zzj
 * @email 1035666345@qq.com
 * @date 2021-12-30 11:14:35
 */
@Mapper
public interface SysProjectCommentMapper {

	int add(SysProjectCommentEntity projectComment);

	SysProjectCommentEntity findById(String id);

	List<SysProjectCommentEntity> list(@Param("projectId") String projectId);

	List<SysProjectCommentEntity> list(@Param("projectId") String projectId,@Param("auditFlag") String auditFlag);
}
