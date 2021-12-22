package com.cgzd.domain.account.service.integral.impl;

import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.system.school.pojo.integral.dto.IntegralListQueryDTO;
import com.cgzd.common.system.school.pojo.integral.entity.IntegralRecordDO;
import com.cgzd.common.system.school.pojo.integral.vo.IntegralRecordVO;
import com.cgzd.domain.account.mapper.integral.IIntegralRecordMapper;
import com.cgzd.domain.account.service.integral.IIntegralRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : fht
 * @date : 2021/11/16 19:51
 * @description : 积分记录 - IntegralRecordServiceImpl
 */
@Slf4j
@Service
public class IntegralRecordServiceImpl implements IIntegralRecordService {

    @Autowired
    private IIntegralRecordMapper integralRecordMapper;


    @Override
    public BaseResponse<List<IntegralRecordVO>> selectList(IntegralListQueryDTO queryDTO) {
        //result
        List<IntegralRecordVO> result = new ArrayList<>();
        //列表查询 - 根据 学员ID、创建时间
        List<IntegralRecordDO> list = integralRecordMapper.selectList(queryDTO);
        list.forEach(integralRecordDO -> {
            //DO - VO
            IntegralRecordVO vo = integralRecordDO.getVO();
            result.add(vo);
        });
        return BaseResponse.success(result);
    }

}
