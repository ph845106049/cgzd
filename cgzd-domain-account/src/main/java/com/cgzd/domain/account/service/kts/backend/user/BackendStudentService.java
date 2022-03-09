package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.io.OutputStream;
import java.util.Collection;
import java.util.List;

/**
 * 用户管理-学生管理
 * @author wangnan
 * @create 2022/2/8
 */
public interface BackendStudentService {
    /**
     * 添加
     * @param studentAddParam
     * @return
     */
     BaseResponse<Boolean> add(StudentAddParam studentAddParam) ;

    /**
     * 搜索
     * @param studentSearchParam
     * @return
     */
     BaseResponse<PageResult<StudentSearchResultDto>> search(StudentSearchParam studentSearchParam) ;

    /**
     * 查询详情
     * @param userDataId
     * @return
     */
     BaseResponse<StudentDetailVo> getDetail(Integer userDataId) ;

    /**
     * 修改
     * @param studentUpdateParam
     * @return
     */
     BaseResponse<Boolean> editDetail(StudentUpdateParam studentUpdateParam) ;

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

    /**
     * 批量导入学生
     * @param importParams
     * @param  userId 登录用户Id
     * @return
     */
    BaseResponse<ImportResultData> batchCreateForImportExcel(List<StudentExcelImportParam> importParams, Integer userId);

    /**
     * 生成批量导入的错误信息的Excel文件流
     * @param downloadKey
     * @param userId
     * @param  outputStream
     * @return
     */
    void downloadImportErrorInfoExcel(OutputStream outputStream,String downloadKey, Integer userId) throws Exception;

    /**
     * 根据uuid集合，批量获得学生信息
     * @param uuids
     * @return
     */
    List<StudentSearchResultDto>  getStudentListByUuids(Collection<Integer> uuids);
}
