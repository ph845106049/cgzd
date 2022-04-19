package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.vo.SysAccountProductVO;

import java.util.List;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date
 * @Description <用户账户和币充值服务类>
 * @Copyright <成功之道>
 */
public interface ISysAccountProductService {

    /**
     * @description: 用户账户和币充值商品列表
     * @author lichangtong
     * @date 2022/03/31 14:17
     * @version 1.0
     */
    List<SysAccountProductVO> accountProductList(SysAccountProductDTO sysAccountProductDTO);
}
