package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.kts.h5.UserDetailCard;
import com.cgzd.common.account.dto.kts.h5.UserDetailResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author dlkang
 * @create 2022/3/3 14:49
 * @description
 */
@Mapper
public interface KtsH5UserMapper {

    /**
     * 通过userId、userSource获取用户详情
     *
     * @param userId     用户id
     * @param userSource 用户类型
     * @return
     */
    UserDetailCard userDetail(@Param("userId") Long userId, @Param("userSource") String userSource, @Param("cardFlag") boolean cardFlag);
}
