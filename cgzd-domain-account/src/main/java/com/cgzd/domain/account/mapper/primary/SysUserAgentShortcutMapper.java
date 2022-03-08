package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.vo.SysUserAgentShortcutItemVo;
import com.cgzd.domain.account.entity.SysUserAgentShortcut;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 代理商用户快捷方式 Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2021-12-31
 */
@Mapper
public interface SysUserAgentShortcutMapper {

    /**
     * 插入代理商用户快捷方式
     * @param record 实体
     * @return 成功行数
     */
    int insert(SysUserAgentShortcut record);

    /**
     * 动态插入代理商用户快捷方式
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(SysUserAgentShortcut record);

    /**
     * 根据id更新代理商用户快捷方式
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(SysUserAgentShortcut record);

    /**
     * 根据id统计代理商用户快捷方式数量
     * @param id 代理商用户快捷方式id
     * @return 代理商用户快捷方式数量
     */
    int count(Long id);

    /**
     * 根据id查询代理商用户快捷方式
     * @param id 代理商用户快捷方式id
     * @return 代理商用户快捷方式信息
     */
    SysUserAgentShortcut selectById(Long id);

    /**
     * 根据userId查询快捷方式列表
     * @param userId 代理商用户id
     * @return 快捷方式列表
     */
    List<SysUserAgentShortcutItemVo> selectByUserId(Long userId);
}
