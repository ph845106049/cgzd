package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.vo.SysAccountProductVO;
import com.cgzd.domain.account.entity.SysAccountProduct;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysAccountProductMapper {
    /**
     * @description: 用户账户和币充值商品列表
     * @author lichangtong
     * @date 2022/03/31 14:17
     * @version 1.0
     */
    List<SysAccountProductVO> getAccountProductList(SysAccountProductDTO sysAccountProductDTO);

}