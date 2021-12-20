package com.cgzd.domain.account.service.certificate;

import com.cgzd.common.account.dto.certificate.CertificateCheckCheckDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckInsertDTO;
import com.cgzd.common.account.dto.certificate.CertificateCheckQueryDTO;
import com.cgzd.common.account.vo.certificate.CertificateCheckInfoVO;
import com.cgzd.common.account.vo.certificate.CertificateCheckVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.github.pagehelper.PageInfo;

/**
 * @author : fht
 * @date : 2021/12/16 14:31
 * @description : 结业证书审核 - ICertificateCheckService
 */
public interface ICertificateCheckService {

    /**
     * 新增插入
     *
     * @param dto
     * @return
     */
    BaseResponse insert(CertificateCheckInsertDTO dto);

    /**
     * 审核
     *
     * @param dto
     * @return
     */
    BaseResponse check(CertificateCheckCheckDTO dto);

    /**
     * 根据ID查询
     *
     * @param id
     * @return
     */
    BaseResponse<CertificateCheckInfoVO> selectById(Long id);

    /**
     * 手机号查询
     *
     * @param id
     * @return
     */
    BaseResponse<String> phone(Long id);

    /**
     * 根据用户ID查询
     *
     * @param userId
     * @return
     */
    BaseResponse<CertificateCheckInfoVO> selectByUserId(Long userId);

    /**
     * 分页列表查询
     *
     * @param queryDTO
     * @return
     */
    BaseResponse<PageInfo<CertificateCheckVO>> pageList(CertificateCheckQueryDTO queryDTO);

}