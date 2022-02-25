package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.vo.AddressVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AddressMapper {

    /**
     * @description: 根据学员ID获取学员所有地址
     * @author suoyb
     * @date 2021/11/23 10:50
     * @version 1.0
     */
    List<AddressVO> getAddressList(String userId);
}
