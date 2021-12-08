package com.cgzd.domain.account.dao;

import java.util.List;

import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.vo.AppUserBaseVo;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserInfoVo;
import com.cgzd.domain.account.entity.AppUserInfo;
import com.cgzd.domain.account.entity.SysUserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestParam;

import com.cgzd.common.pojo.user.entity.UserInfoDO;
import com.cgzd.common.pojo.user.dto.UserInfoDTO;

@Mapper
public interface SysUserInfoDao {

	int insertUserInfo(@RequestParam("sysUserInfo") SysUserInfo sysUserInfo);

	SysUserInfo getUserInfo(@RequestParam("sysUserInfoDTO") SysUserInfoDto sysUserInfoDTO);

	/**
	 * @param userIds
	 * @description 批量查询
	 * @author wn
	 * @updateTime 2021/11/8
	 * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.domain.account.entity.SysUserInfo>
	 */
	List<SysUserInfoVo> getSysUserByIds(@Param("userIds") List<Long> userIds);

	/**
	 * 根据手机号查询用户数量
	 * @param phoneNumber
	 * @return
	 */
	public Integer getSysUserInfoByPhone(@Param("phoneNumber")String phoneNumber);

    /**
     * 更新中台系统登录账号 根据手机号（登录账号）
     * @param mobile
     * @param oldMobile
     * @return
     */
	int updateSysUserMobile(@Param("mobile")String mobile,
                            @Param("oldMobile")String oldMobile);

	String selectUserNameByPhone(@Param("phone")String phone);

	/**
     * 获取所有用户字典
     * @return 所有用户
     */
	List<SysUserDictVo> selectAllSysUserDicts();

	/**
	 * 批量查询用户名称
	 * @param userIds 用户id列表
	 * @return 用户名称列表
	 */
	List<SysUserDictVo> selectUserNameByUserIds(@Param("userIds") List<Long> userIds);
}
