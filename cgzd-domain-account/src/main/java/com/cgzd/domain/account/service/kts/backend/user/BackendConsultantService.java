package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantAddParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.vo.kts.userdata.ConsultantDetailVo;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;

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
public interface BackendConsultantService {

    /**
     * 添加教室
     * @param studentAddParam
     * @return
     */
    BaseResponse<Boolean> add(@Validated ConsultantAddParam studentAddParam);

    /**
     * 获得详情
     * @param uuid
     */
    BaseResponse<ConsultantDetailVo> getDetail(Integer uuid);

    /**
     * 编辑
     *
     * @param studentUpdateParam
     * @return
     */
    BaseResponse<Boolean> editDetail(@RequestBody @Valid  @NotNull(message = "进行编辑咨询师信息的参数不能为空") ConsultantUpdateParam studentUpdateParam);

    /**
     * 搜索
     * @param consultantSearchParam
     * @return
     */
    BaseResponse<PageResult<ConsultantSearchResultDto>> query(@RequestBody @Valid ConsultantSearchParam consultantSearchParam);

    /**
     * 批量导入
     * @param importParams
     * @param backendLoginUserId
     * @return
     */
    BaseResponse<ImportResultData> batchCreateForImportExcel(@Valid @Size(min = 1,message = "咨询师批量导入信息至少包含一条数据") List<ConsultantExcelImportParam> importParams, Integer backendLoginUserId);

    /**
     * 下载批量导入错误信息
     * @param outputStream
     * @param downloadKey
     * @param userId
     * @throws Exception
     */
    void downloadImportErrorInfoExcel(OutputStream outputStream, String downloadKey, Integer userId) throws Exception;

    /**
     * 重置密码
     * @param uuid
     * @return
     */
    BaseResponse<Boolean> resetPassword(Integer uuid);

}
