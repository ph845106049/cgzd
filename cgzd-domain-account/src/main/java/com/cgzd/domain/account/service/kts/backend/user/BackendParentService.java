package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentUpdateParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.ParentDetailVo;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.OutputStream;
import java.util.List;

/**
 * 用户管理-学生管理
 * @author wangnan
 * @create 2022/2/8
 */
public interface BackendParentService {

    /**
     * 添加
     * @param parentAddParam
     * @return
     */
     BaseResponse<Boolean> add(@Valid ParentAddParam parentAddParam) ;

    /**
     * 搜索
     * @param searchParam
     * @return
     */
     BaseResponse<PageResult<ParentSearchResultDto>> search(@Valid ParentSearchParam searchParam) ;

    /**
     * 查询详情
     * @param parentUuid
     * @return
     */
     BaseResponse<ParentDetailVo> getDetail(@NotNull(message = "查询家长详情业务,uuid不能为空") Integer parentUuid) ;

    /**
     * 修改
     * @param updateParam
     * @return
     */
     BaseResponse<Boolean> editDetail(@Valid ParentUpdateParam updateParam) ;

    /**
     * 设置状态-激活
     * @param uuid
     * @return
     */
     BaseResponse<Boolean> editStatusEnabled(@NotNull(message = "家长管理置状态-激活,uuid不能为空") Integer uuid) ;

    /**
     * 设置状态-冻结
     * @param uuid
     * @return
     */
     BaseResponse<Boolean> editStatusDisabled(@NotNull(message = "家长管理置状态-冻结,uuid不能为空")  Integer uuid) ;


}
