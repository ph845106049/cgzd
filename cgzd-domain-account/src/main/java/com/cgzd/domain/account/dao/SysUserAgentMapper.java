package com.cgzd.domain.account.dao;

import com.cgzd.domain.account.entity.SysUserAgent;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 代理商用户 Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-03
 */
@Mapper
public interface SysUserAgentMapper {

    /**
     * 插入代理商用户
     *
     * @param record 实体
     * @return 成功行数
     */
    int insert(SysUserAgent record);

    /**
     * 动态插入代理商用户
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(SysUserAgent record);

    /**
     * 根据id更新代理商用户
     *
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(SysUserAgent record);

    /**
     * 根据id统计代理商用户数量
     *
     * @param id 代理商用户id
     * @return 代理商用户数量
     */
    int count(Long id);

    /**
     * 根据id查询代理商用户
     *
     * @param id 代理商用户id
     * @return 代理商用户信息
     */
    SysUserAgent selectById(Long id);

    /**
     * 根据账号查询代理商用户信息
     *
     * @param account account
     * @return 代理商用户信息
     */
    SysUserAgent selectByAccount(String account);
}
