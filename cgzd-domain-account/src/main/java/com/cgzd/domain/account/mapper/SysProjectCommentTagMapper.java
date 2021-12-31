package com.cgzd.domain.account.mapper;

import com.cgzd.domain.account.entity.SysProjectCommentTagEntity;
import org.apache.ibatis.annotations.Mapper;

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

	int add(SysProjectCommentTagEntity projectCommentTag);

	void insertBatch(List<SysProjectCommentTagEntity> tagList);

	List<SysProjectCommentTagEntity> list(List<String> projectCommentIds);
}
