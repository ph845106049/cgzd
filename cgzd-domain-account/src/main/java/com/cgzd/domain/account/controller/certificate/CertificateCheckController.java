package com.cgzd.domain.account.controller.certificate;

import com.alibaba.fastjson.JSON;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.certificate.CertificateCheckCheckDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckInsertDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckQueryDTO;
import com.cgzd.common.account.vo.certificate.CertificateCheckInfoVO;
import com.cgzd.common.account.vo.certificate.CertificateCheckVO;
import com.cgzd.common.base.header.BaseHeader;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.certificate.ICertificateCheckService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

/**
 * @author : fht
 * @date : 2021/12/16 14:44
 * @description : 结业证书审核 - CertificateCheckController
 */
@Slf4j
@RestController
@RequestMapping("/certificate/check")
public class CertificateCheckController extends BaseHeader {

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
        log.info("CertificateCheckController insert - dto : {}", JSON.toJSONString(dto));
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
        log.info("CertificateCheckController check - dto : {}", JSON.toJSONString(dto));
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
     * 手机号查询
     *
     * @param id
     * @return
     */
    @GetMapping(value = "phone/v1/{id}")
    public BaseResponse<String> phone(@PathVariable(value = "id") Long id) {
        log.info("CertificateCheckController phone - id : {}", id);
        return certificateCheckService.phone(id);
    }

    /**
     * 用户结业证书审核信息查询 - 当前登录人
     *
     * @return
     */
    @GetMapping(value = "findByUser/v1")
    public BaseResponse<CertificateCheckInfoVO> findByUser() {
        Long userId = Long.valueOf(getHeaderUserId());
        if (Objects.isNull(userId)) {
            throw new CgzdBaseException(CodeConsEnum.USER_ID_NOT_EXIST);
        }
        log.info("CertificateCheckController findByUser - userId : {}", userId);
        return certificateCheckService.selectByUserId(userId);
    }

    /**
     * 用户结业证书审核信息查询 - 根据 appUserID 查询
     *
     * @param userId
     * @return
     */
    @GetMapping(value = "findByUserId/v1")
    public BaseResponse<CertificateCheckInfoVO> findByUserId(@RequestParam(value = "userId") Long userId) {
        log.info("CertificateCheckController findByUserId - userId : {}", userId);
        return certificateCheckService.selectByUserId(userId);
    }

    /**
     * 分页列表查询
     *
     * @param queryDTO
     * @return
     */
    @PostMapping(value = "page/list/v1")
    public BaseResponse<PageInfo<CertificateCheckVO>> pageList(@RequestBody @Validated CertificateCheckQueryDTO queryDTO) {
        log.info("CertificateCheckController pageList - queryDTO : {}", JSON.toJSONString(queryDTO));
        return certificateCheckService.pageList(queryDTO);
    }

}