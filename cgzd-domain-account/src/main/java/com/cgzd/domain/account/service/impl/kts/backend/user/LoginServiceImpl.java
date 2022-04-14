package com.cgzd.domain.account.service.impl.kts.backend.user;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.AppUserInfoDto;
import com.cgzd.common.account.vo.AppUserInfoVo;
import com.cgzd.common.account.vo.SysUserInfoResultVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.SysUserInfo;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.service.kts.backend.user.LoginService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author cgzd
 * @version 1.0
 * @ClassName: LoginServiceImpl
 * @description: TODO
 * @date 2022/3/7 15:07
 */

@Slf4j
@Service
public class LoginServiceImpl implements LoginService {


    @Resource
    private KtsBackendUserSearchMapper userDao;

    @Override
    public BaseResponse<AppUserInfoVo> getKtsUserInfo(AppUserInfoDto dto) {
        log.info("LoginService  getKtsUserInfo ={} ", dto);
        if (StringUtils.isBlank(dto.getPhoneNumber())) {
            return BaseResponse.error(CodeConsEnum.PHONE_NUM_NOT_EMPTY.getCode(), CodeConsEnum.PHONE_NUM_NOT_EMPTY.getMsg());
        }
        AppUserInfoVo userInfo =  userDao.selectByPhone(dto);
        log.info("心里云查询用户信息结果 userInfo={}", userInfo);
        return BaseResponse.success(userInfo);
    }
}