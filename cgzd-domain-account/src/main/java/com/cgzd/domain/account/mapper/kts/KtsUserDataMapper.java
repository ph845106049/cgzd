package com.cgzd.domain.account.mapper.kts;

import com.cgzd.domain.account.entity.kts.KtsUserData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KtsUserDataMapper extends tk.mybatis.mapper.common.Mapper<KtsUserData>{

    /**
     * @description: 根据身份证查询
     * @author cgzd
     * @date 2022/4/6 19:45
     * @version 1.0
     */
    @Select("SELECT * FROM kts_user_data WHERE idcard =#{idcard} AND source =#{source} AND status = 1 AND deleted_at IS NULL")
    List<KtsUserData> selectByIdcardSourceStateDelete(@Param("idcard") String idcard, @Param("source")String source);
}