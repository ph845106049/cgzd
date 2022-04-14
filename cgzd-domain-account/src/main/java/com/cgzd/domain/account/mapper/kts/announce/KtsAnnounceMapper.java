package com.cgzd.domain.account.mapper.kts.announce;

import com.cgzd.domain.account.entity.kts.announce.KtsAnnounce;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface KtsAnnounceMapper extends tk.mybatis.mapper.common.Mapper<KtsAnnounce>{

    /**
     * 保存报名数量
     * @param announceId
     * @param count
     * @return
     */
    int computerAppliesTotal(@Param("announceId") Integer announceId,@Param("count") Integer count);
}
