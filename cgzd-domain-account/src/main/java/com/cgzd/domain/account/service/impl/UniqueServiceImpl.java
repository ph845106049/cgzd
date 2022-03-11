package com.cgzd.domain.account.service.impl;

import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.unique.dto.UniqueKey;
import com.cgzd.unique.feign.UniqueFeign;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 主键获取
 * @author cgzd
 * @version 1.0
 * @ClassName: UniqueServiceImpl
 * @description: TODO
 * @date 2022/3/8 16:38
 */
@Service
public class UniqueServiceImpl implements UniqueService {

    /**
     * 雪花算法code
     */
    public static final String SNOWFLAKES_CODE_KEY = "snowflakes";

    @Resource
    private UniqueFeign uniqueFeign;

    @Override
    public Long getSnowKey() {
        UniqueKey key = ResultUtil.feignResult(uniqueFeign::get, SNOWFLAKES_CODE_KEY, "获取主键");
        if (key == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "获取主键失败");
        }
        return Long.parseLong(key.getKey());
    }

    @Override
    public List<Long> getSnowKeys(Integer length) {
        UniqueKey key = ResultUtil.feignResult(uniqueFeign::getList, SNOWFLAKES_CODE_KEY, length, "获取主键");
        if (key == null || CollectionUtils.isEmpty(key.getKeys()) || key.getKeys().size() != length) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "获取主键失败");
        }
        return key.getKeys().stream().map(Long::parseLong).collect(Collectors.toList());
    }
}

