package com.cgzd.domain.account.mapper.primary;

import com.cgzd.domain.account.entity.SysProjectCommentTagEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目评价 标签关联 mapper
 *
 * @author zzj
 * @email 1035666345@qq.com
 * @date 2021-12-30 11:14:35
 */
@Mapper
public interface SysProjectCommentTagMapper {

	void insertBatch(List<SysProjectCommentTagEntity> tagList);

	List<SysProjectCommentTagEntity> listByProjectCommentIds(@Param("list") List<String> projectCommentIds);
}
