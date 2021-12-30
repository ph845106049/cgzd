package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.AppProjectCommentDto;
import com.cgzd.common.account.vo.AppProjectCommentTagVo;
import com.cgzd.common.account.vo.AppProjectCommentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.UserAddress;

import java.util.List;

/**
 * 项目评价service
 *
 * @author zzj
 * @date 2021-12-30 11:14:35
 */
public interface SysProjectCommentService {

	BaseResponse<Boolean> add(AppProjectCommentDto projectCommentDto) throws Exception;

	BaseResponse<Boolean> check(String projectId);

	BaseResponse<Boolean> delete(String id);

	BaseResponse<List<AppProjectCommentVo>> list(String projectId);

	BaseResponse<List<AppProjectCommentTagVo>> tagList();
}
