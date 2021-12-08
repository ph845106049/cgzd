package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserItemVo;
import com.cgzd.common.pojo.account.dto.AppUserInfoDTO;
import com.cgzd.common.pojo.account.dto.SysUserInfoDTO;
import com.cgzd.common.pojo.account.entity.AppUserInfo;
import com.cgzd.common.pojo.account.entity.SysUserInfo;
import com.cgzd.common.pojo.account.vo.AppUserInfoVO;
import com.cgzd.common.pojo.account.vo.SysUserInfoVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.pojo.user.dto.UserInfoDTO;
import com.cgzd.feign.account.feign.AccountFeign;
import com.github.pagehelper.PageInfo;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * @author zxz
 * @Version v1.0
 * @ClassName
 * @Date 2021/9/29 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@Component
public class AccountFeignFallback implements FallbackFactory<AccountFeign> {

    @Override
    public AccountFeign create(Throwable throwable) {
        log.error("请求用户中心出错: {}", throwable.getMessage());
        return new AccountFeign() {

            @Override
            public int updateUserInfo(UserInfoDTO userInfoDTO) {
                return 0;
            }

            @Override
            public BaseResponse<PageInfo> getUserList(int pageNo, int pageSize) {
                return null;
            }

			@Override
			public BaseResponse<SysUserInfoVO> getSysUserInfo(SysUserInfoDTO sysUserInfoDTO) {
				// TODO Auto-generated method stub
				return null;
			}

			@Override
			public BaseResponse addAppUserInfo(AppUserInfo appUserInfo) {
				// TODO Auto-generated method stub
				return null;
			}

            @Override
            public BaseResponse saveOrUpdate(AppUserInfoDTO appUserInfoDTO) {
                return null;
            }

            @Override
			public BaseResponse<AppUserInfoVO> getAppUserInfo(AppUserInfoDTO appUserInfoDTO) {
				// TODO Auto-generated method stub
				return null;
			}

            @Override
            public BaseResponse<Boolean> findPhoneNumBindStatus(String openId) {
                return null;
            }

            @Override
            public BaseResponse bindPhoneNum(AppUserInfoDTO dto) {
                return null;
            }

            @Override
            public BaseResponse<List<AppUserInfoVO>> findAppUserInfoByUserIdList(List<Long> userIds) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVO> registerAppUserInfoByCRM(AppUserInfoDTO dto) {
                return null;
            }

            @Override
            public BaseResponse<List<SysUserItemVo>> getSysUserByUserIds(List<Long> userIds) {
                return null;
            }

            @Override
            public BaseResponse<List<SysUserDictVo>> getUsernames(List<Long> userIds) {
                return null;
            }
        };
    }
}
