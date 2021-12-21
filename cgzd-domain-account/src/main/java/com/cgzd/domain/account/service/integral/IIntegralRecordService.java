package com.cgzd.domain.account.service.integral;

import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.system.school.pojo.integral.dto.IntegralListQueryDTO;
import com.cgzd.common.system.school.pojo.integral.vo.IntegralRecordVO;

import java.util.List;

/**
 * @author : fht
 * @date : 2021/11/16 19:49
 * @description : 积分记录 - IIntegralRecordService
 */
public interface IIntegralRecordService {

    /**
     * 列表查询
     *
     * @param queryDTO 学员ID
     * @return
     */
    BaseResponse<List<IntegralRecordVO>> selectList(IntegralListQueryDTO queryDTO);

}