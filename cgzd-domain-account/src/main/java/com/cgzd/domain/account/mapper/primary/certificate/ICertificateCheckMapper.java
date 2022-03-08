package com.cgzd.domain.account.mapper.primary.certificate;

import com.cgzd.common.account.dto.certificate.CertificateCheckQueryDTO;
import com.cgzd.domain.account.entity.certificate.CertificateCheckDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author : fht
 * @date : 2021/12/16 13:38
 * @description : 结业证书审核 - ICertificateCheckMapper
 */
@Mapper
public interface ICertificateCheckMapper {

    /**
     * 新增插入
     *
     * @param certificateCheckDO
     * @return
     */
    Integer insert(CertificateCheckDO certificateCheckDO);

    /**
     * 更新修改
     *
     * @param certificateCheckDO
     * @return
     */
    Integer update(CertificateCheckDO certificateCheckDO);

    /**
     * 根据ID查询
     *
     * @param id
     * @return
     */
    CertificateCheckDO selectById(@Param(value = "id") Long id);

    /**
     * 根据 userId 查询
     *
     * @param userId
     * @return
     */
    CertificateCheckDO selectByUserId(@Param(value = "userId") Long userId);

    /**
     * 分页列表查询
     *
     * @param queryDTO
     * @return
     */
    List<CertificateCheckDO> selectPageList(@Param(value = "queryDTO") CertificateCheckQueryDTO queryDTO);

}
