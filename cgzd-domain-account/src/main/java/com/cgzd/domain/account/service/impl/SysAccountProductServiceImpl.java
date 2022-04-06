/**
 * FileName: SysAccountProductServiceImpl
 * Author:   lichangtong
 * Date:     2022/3/31 14:10
 * Description: 用户账户充值商品实现类
 * History:
 */

package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.vo.SysAccountProductVO;
import com.cgzd.common.util.RedisService;
import com.cgzd.domain.account.constants.RedisConstants;
import com.cgzd.domain.account.mapper.primary.SysAccountProductMapper;
import com.cgzd.domain.account.service.ISysAccountProductService;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 14:10
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */

@Service
@Slf4j
public class SysAccountProductServiceImpl implements ISysAccountProductService {
    @Autowired
    private SysAccountProductMapper sysAccountProductMapper;
    @Autowired
    private RedisService redisUtil;

    @Override
    public List<SysAccountProductVO> accountProductList(SysAccountProductDTO sysAccountProductDTO) {

        String productId = StringUtils.isEmpty(sysAccountProductDTO.getProductId()) ?
                "0" : sysAccountProductDTO.getProductId();
        String key = String.format(RedisConstants.CGZD_ACCOUNT_PRODUCT_LIST, sysAccountProductDTO.getPageNum(),
                sysAccountProductDTO.getPageSize(), productId);
        //获取缓存
        List<SysAccountProductVO> cacheList = redisUtil.getCacheList(key);
        if (!CollectionUtils.isEmpty(cacheList)) {
            return cacheList;
        }
        //分页
        PageHelper.startPage(sysAccountProductDTO.getPageNum(), sysAccountProductDTO.getPageSize());
        List<SysAccountProductVO> productList = sysAccountProductMapper.getAccountProductList(sysAccountProductDTO);
        if (CollectionUtils.isEmpty(productList)) {
            return new ArrayList();
        }
        //缓存
        redisUtil.setCacheList(key, productList);
        //默认缓存24小时
        redisUtil.expire(key, 24 * 60 * 60L);
        return productList;
    }
}
