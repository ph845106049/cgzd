package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppProjectCommentDto;
import com.cgzd.common.account.dto.projectcomment.AppCommentQueryDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentAuditDto;
import com.cgzd.common.account.dto.projectcomment.SysCommentQueryDto;
import com.cgzd.common.account.vo.AppProjectCommentTagVo;
import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.account.vo.SysProjectCommentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.github.pagehelper.PageInfo;
import java.util.List;
import java.util.Optional;

/**
 * 项目评价service
 *
 * @author zzj
 * @date 2021-12-30 11:14:35
 */
public interface SysProjectCommentService {

	BaseResponse<Boolean> add(AppProjectCommentDto projectCommentDto) throws Exception;

	BaseResponse<Boolean> check(String projectId);

	BaseResponse<AppProjectCommentVo> findByIdForApp(String id);

	BaseResponse<SysProjectCommentVo> findByIdForAdmin(String id);

	BaseResponse<Boolean> audit(SysCommentAuditDto auditDto);

	BaseResponse<Boolean> delete(String id);

	BaseResponse<PageInfo<AppProjectCommentVo>> list(String projectId, AppCommentQueryDto queryDTO) throws Exception;

	BaseResponse<PageInfo<SysProjectCommentVo>> list(SysCommentQueryDto queryDto) throws Exception;

	BaseResponse<List<AppProjectCommentTagVo>> tagList();

	Boolean incrementUpNum(String id);

	Boolean decrementUpNum(String id);
}
