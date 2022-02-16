package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;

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
     * @param studentAddParam
     * @return
     */
     BaseResponse<Boolean> add(ParentAddParam studentAddParam) ;

    /**
     * 搜索
     * @param studentSearchParam
     * @return
     */
     BaseResponse<PageResult<StudentSearchResultDto>> search(ParentAddParam studentSearchParam) ;

    /**
     * 查询详情
     * @param parentUuid
     * @return
     */
     BaseResponse<StudentDetailVo> getDetail(Integer parentUuid) ;

    /**
     * 修改
     * @param studentUpdateParam
     * @return
     */
     BaseResponse<Boolean> editDetail(ParentStudentInfo studentUpdateParam) ;

    /**
     * 设置状态-激活
     * @param uuid
     * @return
     */
     BaseResponse<Boolean> editStatusEnabled(Integer uuid) ;

    /**
     * 设置状态-冻结
     * @param uuid
     * @return
     */
     BaseResponse<Boolean> editStatusDisabled(Integer uuid) ;

}
