package com.cgzd.domain.account.mapper.kts;

import java.util.List;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import com.cgzd.domain.account.entity.kts.KtsDepts;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.hibernate.validator.constraints.NotEmpty;

@Mapper
public interface KtsUsersMapper extends tk.mybatis.mapper.common.Mapper<KtsUsers>{

}