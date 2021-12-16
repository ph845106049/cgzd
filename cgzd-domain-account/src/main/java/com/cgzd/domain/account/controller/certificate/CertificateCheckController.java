package com.cgzd.domain.account.controller.certificate;

import com.cgzd.common.account.dto.certificate.CertificateCheckCheckDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckInsertDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckQueryDTO;
import com.cgzd.common.account.vo.certificate.CertificateCheckInfoVO;
import com.cgzd.common.account.vo.certificate.CertificateCheckVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.certificate.ICertificateCheckService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author : fht
 * @date : 2021/12/16 14:44
 * @description : 结业证书审核 - CertificateCheckController
 */
@Slf4j
@RestController
@RequestMapping("/certificate/check")
public class CertificateCheckController {

    @Autowired
    private ICertificateCheckService certificateCheckService;


    /**
     * 新增插入
     *
     * @param dto
     * @return
     */
    @PostMapping(value = "insert/v1")
    public BaseResponse insert(@RequestBody @Validated CertificateCheckInsertDTO dto) {
        log.info("CertificateCheckController insert - dto : {}", dto);
        return certificateCheckService.insert(dto);
    }

    /**
     * 审核
     *
     * @param dto
     * @return
     */
    @PutMapping(value = "check/v1")
    public BaseResponse check(@RequestBody @Validated CertificateCheckCheckDTO dto) {
        log.info("CertificateCheckController check - dto : {}", dto);
        return certificateCheckService.check(dto);
    }

    /**
     * 基本信息查询
     *
     * @param id
     * @return
     */
    @GetMapping(value = "info/v1/{id}")
    public BaseResponse<CertificateCheckInfoVO> info(@PathVariable(value = "id") Long id) {
        log.info("CertificateCheckController info - id : {}", id);
        return certificateCheckService.selectById(id);
    }

    /**
     * 分页列表查询
     *
     * @param queryDTO
     * @return
     */
    @PostMapping(value = "page/list/v1")
    public BaseResponse<PageInfo<CertificateCheckVO>> pageList(@RequestBody @Validated CertificateCheckQueryDTO queryDTO) {
        log.info("CertificateCheckController pageList - queryDTO : {}", queryDTO);
        return certificateCheckService.pageList(queryDTO);
    }

}