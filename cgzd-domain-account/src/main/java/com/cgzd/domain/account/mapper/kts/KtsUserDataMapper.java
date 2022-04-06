package com.cgzd.domain.account.mapper.kts;

import com.cgzd.domain.account.entity.kts.KtsUserData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KtsUserDataMapper extends tk.mybatis.mapper.common.Mapper<KtsUserData>{

    @Select("SELECT * FROM kts_user_data WHERE idcard =#{idcard} AND source =#{source} AND status = 1 AND deleted_at IS NOT NULL")
    List<KtsUserData> selectByIdcardSourceStateDelete(String idcard,String source);
}