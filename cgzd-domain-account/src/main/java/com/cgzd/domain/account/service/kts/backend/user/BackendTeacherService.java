package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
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

import javax.validation.Valid;
import java.util.List;

/**
 * @author dlkang
 * @create 2022/3/2 18:33
 * @description
 */
public interface BackendTeacherService {

    /**
     * 添加教室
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
    BaseResponse<Boolean> editDetail(@RequestBody @Valid TeacherUpdateParam studentUpdateParam);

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
    BaseResponse<ImportResultData> batchCreateForImportExcel(@Valid List<TeacherExcelImportParam> importParams, Integer backendLoginUserId);
}
