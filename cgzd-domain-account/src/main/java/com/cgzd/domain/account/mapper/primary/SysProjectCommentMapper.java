package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.projectcomment.SysCommentCountDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentAuditDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentQueryDto;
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

	int audit(SysCommentAuditDto auditDto);

	SysProjectCommentEntity findByIdForApp(String id);

	SysProjectCommentEntity findByIdForAdmin(String id);

	List<SysProjectCommentEntity> listForApp(@Param("projectId") String projectId);

	List<SysProjectCommentEntity> listForAdmin(SysCommentQueryDto queryDto);

	int count(SysCommentCountDto countDto);

	int setUpNum(@Param("id") String id, @Param("curUpNum") Integer curUpNum,@Param("oldUpNum") Integer oldUpNum);
}
