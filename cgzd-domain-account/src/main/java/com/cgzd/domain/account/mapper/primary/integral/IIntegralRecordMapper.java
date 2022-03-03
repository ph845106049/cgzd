package com.cgzd.domain.account.mapper.primary.integral;

import com.cgzd.common.account.dto.IntegralListQueryDTO;
import com.cgzd.domain.account.entity.IntegralRecordDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author : fht
 * @date : 2021/11/16 15:58
 * @description : 积分记录 - Dao
 */
@Mapper
public interface IIntegralRecordMapper {

    /**
     * 新增插入
     *
     * @param integralRecordDO
     * @return
     */
    Integer insert(IntegralRecordDO integralRecordDO);

    /**
     * 列表查询
     *
     * @param queryDTO
     * @return
     */
    List<IntegralRecordDO> selectList(@Param(value = "queryDTO") IntegralListQueryDTO queryDTO);

}
