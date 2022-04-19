package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.dto.SysAccountUserBalanceDTO;
import com.cgzd.common.account.dto.SysUserInfoDto;
import com.cgzd.common.account.dto.sysuser.SysUserSearchParamDto;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.common.account.vo.KtsUsersVO;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.SysUserDictVo;
import com.cgzd.common.account.vo.SysUserInfoResultVo;
import com.cgzd.common.account.vo.SysUserItemVo;
import com.cgzd.common.pojo.account.entity.SysUserInfo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.AccountFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;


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
            public BaseResponse<SysUserInfoResultVo> getSysUserInfo(SysUserInfoDto sysUserInfoDto) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> getAppUserInfo(AppUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<Integer> addAppUserInfo(AppUserInfoDto appUserInfo) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> saveOrUpdate(AppUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<Boolean> findPhoneNumBindStatus(String openId) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> bindPhoneNum(AppUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<List<AppUserInfoVo>> findAppUserInfoByUserIdList(List<Long> userIds) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> registerAppUserInfoByCRM(AppUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> registerAppUserInfoByAgent(AppUserInfoDto dto) {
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

            @Override
            public BaseResponse<AppUserInfoVo> getAppUserByPhone(String phone) {
                return null;
            }

            @Override
            public BaseResponse<List<AppUserInfoVo>> getAppUserByPhoneOrName(String phoneOrName) {
                return null;
            }

            @Override
            public BaseResponse<SysUserInfo> getSysUserByPhone(String phone) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> byUserId(Long userId) {
                return null;
            }


            /**
             * 根据条件查询sysUser
             *
             * @param
             * @return
             */
            @Override
            public BaseResponse<PageResult<SysUserDictVo>> searchSysUser(SysUserSearchParamDto searchParamDto) {
                return null;
            }

            @Override
            public BaseResponse<KtsUsersVO> getEduxlySysUserInfo(SysUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<KtsUsersVO> getEduxlyIdcardUserInfo(SysUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<KtsUsersVO> getEduxlyPhoneInfo(String phone, String source) {
                return null;
            }

            @Override
            public BaseResponse<Map<String, Integer>> getCountByUserId(Long userId) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> getKtsUserInfo(AppUserInfoDto dto) {
                return null;
            }
            @Override
            public BaseResponse<AppUserInfoVo> getUserByOpenId(AppUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<AppUserInfoVo> bindWechaTPhoneNum(AppUserInfoDto dto) {
                return null;
            }

            @Override
            public BaseResponse<List<SysUserDictVo>> getUsernamesList(Set<Long> userIds) {
                return null;
            }

            @Override
            public BaseResponse<Boolean> balanceConsume(SysAccountUserBalanceDTO userBalanceDTO) {
                return null;
            }

        };
    }
}
