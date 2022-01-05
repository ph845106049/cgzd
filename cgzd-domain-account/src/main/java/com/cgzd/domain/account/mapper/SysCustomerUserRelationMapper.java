package com.cgzd.domain.account.mapper;

import com.cgzd.domain.account.entity.SysCustomerUserRelation;
import com.cgzd.domain.account.entity.SysCustomerUserRelationExample;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysCustomerUserRelationMapper {
    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    long countByExample(SysCustomerUserRelationExample example);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int deleteByExample(SysCustomerUserRelationExample example);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int deleteByPrimaryKey(Long id);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int insert(SysCustomerUserRelation record);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int insertSelective(SysCustomerUserRelation record);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    List<SysCustomerUserRelation> selectByExample(SysCustomerUserRelationExample example);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    SysCustomerUserRelation selectByPrimaryKey(Long id);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int updateByExampleSelective(@Param("record") SysCustomerUserRelation record, @Param("example") SysCustomerUserRelationExample example);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int updateByExample(@Param("record") SysCustomerUserRelation record, @Param("example") SysCustomerUserRelationExample example);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int updateByPrimaryKeySelective(SysCustomerUserRelation record);

    /**
     *
     * @mbg.generated Tue Jan 04 18:40:44 CST 2022
     */
    int updateByPrimaryKey(SysCustomerUserRelation record);

    /**
     * 根据c端用户id查询顾问id
     * @param userId c端用户id
     * @return
     */
    Long getCounselorInfo(Long userId);
}