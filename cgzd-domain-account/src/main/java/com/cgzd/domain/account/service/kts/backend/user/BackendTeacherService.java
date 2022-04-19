package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.TeacherDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.constants.HeaderParamName;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.OutputStream;
import java.util.List;

/**
 * @author dlkang
 * @create 2022/3/2 18:33
 * @description
 */
public interface BackendTeacherService {

    /**
     * 添加老师
     * @param studentAddParam
     * @return
     */
    BaseResponse<Boolean> add(@Validated TeacherAddParam studentAddParam);

    /**
     * 获得详情
     * @param uuid
     */
    BaseResponse<TeacherDetailVo> getDetail(@RequestParam("uuid") Integer uuid);

    /**
     * 编辑
     *
     * @param studentUpdateParam
     * @return
     */
    BaseResponse<Boolean> editDetail(@RequestBody @Valid  @NotNull(message = "进行编辑老师信息的参数不能为空") TeacherUpdateParam studentUpdateParam);

    /**
     * 搜索
     * @param studentSearchParam
     * @return
     */
    BaseResponse<PageResult<TeacherDetailVo>> query(@RequestBody @Valid TeacherSearchParam studentSearchParam);

    /**
     * 批量导入
     * @param importParams
     * @param backendLoginUserId
     * @return
     */
    BaseResponse<ImportResultData> batchCreateForImportExcel(@Valid @Size(min = 1,message = "老师批量导入信息至少包含一条数据") List<TeacherExcelImportParam> importParams, Integer backendLoginUserId);

    /**
     * 下载批量导入错误信息
     * @param outputStream
     * @param downloadKey
     * @param userId
     * @throws Exception
     */
    void downloadImportErrorInfoExcel(OutputStream outputStream, String downloadKey, Integer userId) throws Exception;

}
