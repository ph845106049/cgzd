package com.cgzd.domain.account.mapper.kts.announce;

import com.cgzd.domain.account.entity.kts.announce.KtsAnnounceApplies;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface KtsAnnounceAppliesMapper extends tk.mybatis.mapper.common.Mapper<KtsAnnounceApplies>{

    List<KtsAnnounceApplies> getAppliesListByUuid(@Param("uuid") Integer uuid);
}