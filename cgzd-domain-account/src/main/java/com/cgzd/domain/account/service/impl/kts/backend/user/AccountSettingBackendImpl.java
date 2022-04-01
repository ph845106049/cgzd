package com.cgzd.domain.account.service.impl.kts.backend.user;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.account.SettingAccountInfoParam;
import com.cgzd.common.account.dto.kts.backend.user.account.UpdatePasswordParam;
import com.cgzd.common.account.enums.kts.KksGenderEnum;
import com.cgzd.common.account.vo.kts.user.KtsAccountSettingVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.AccountSettingBackendService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.BCryptUtils;
import com.cgzd.domain.account.util.EntityUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/3/16
 */
@Slf4j
@Validated
@Service
public class AccountSettingBackendImpl implements AccountSettingBackendService {
    @Resource
    private KtsUsersMapper ktsUsersMapper;
    @Resource
    private KtsUserDataMapper ktsUserDataMapper;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private KtsUserService ktsUserService;
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> settingAccountInfo(Integer uuid, SettingAccountInfoParam settingParam) {
         final String methodName = "教育心理云后台编辑账户信息";
        KtsUserData userData = userDataService.getUserDataByUserIdWithSource(uuid);
        if (userData==null) {
            String warnMsg = "用户数据未找到";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        Integer userId = userData.getUserId();
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("id", userId);
        List<KtsUsers> list = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            String warnMsg = "用户信息未找到";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        KtsUsers ktsUsers = list.get(0);
        ktsUsers.setPhone(null);
        ktsUsers.setEmail(null);
        String phone = settingParam.getPhone();
        String email = settingParam.getEmail();
        if (StringUtils.isNotBlank(phone)) {
            ktsUsers.setPhone(phone);
        }
        if (StringUtils.isNotBlank(email)) {
            ktsUsers.setEmail(email);
        }
        EntityUtil.setEntityUpdateDate(ktsUsers);
        int i = ktsUsersMapper.updateByPrimaryKey(ktsUsers);
        //个人信息

        Integer gender = settingParam.getGender();
        String realName = settingParam.getRealName();
        KksGenderEnum genderEnum = KksGenderEnum.getById(gender);
        userData.setRealname(realName);
        userData.setSex(genderEnum.getCode().byteValue());

        userData.setIdcard(null);
        userData.setBirthday(null);

        Date birthday = settingParam.getBirthday();
        if (birthday != null) {
            userData.setBirthday(birthday);
        }

        String idCard = settingParam.getIdCard();
        if (StringUtils.isNotBlank(idCard)) {
            userData.setIdcard(idCard);
        }
        EntityUtil.setEntityUpdateDate(userData);
        int s = ktsUserDataMapper.updateByPrimaryKey(userData);
        return BaseResponse.success(true);
    }

    @Override
    public BaseResponse<Boolean> updatePwd(Integer userId, UpdatePasswordParam settingParam) {
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("id", userId);

        List<KtsUsers> list = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            String warnMsg = "用户信息未找到";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        KtsUsers ktsUsers = list.get(0);
        String password = ktsUsers.getPassword();
        String currentPwd = settingParam.getCurrentPwd();
        String newPwd = settingParam.getNewPwd();
        String newPwdAgain = settingParam.getNewPwdAgain();

        if (StringUtils.isEmpty(newPwd)) {
            String warnMsg = "新密码不能为空";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }

        if (!newPwd.equals(newPwdAgain)) {
            String warnMsg = "新密码与确认密码内容不一致";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }

        boolean checkpw = BCryptUtils.checkpw(currentPwd, password);
        if (!checkpw) {
            String warnMsg = "当前密码不正确";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }

        String hashpw = BCryptUtils.hashpw(newPwd);
        ktsUsers.setPassword(hashpw);
        EntityUtil.setEntityUpdateDate(ktsUsers);
        int i = ktsUsersMapper.updateByPrimaryKey(ktsUsers);
        return BaseResponse.success(true);
    }

    @Override
    public BaseResponse<KtsAccountSettingVo> getAccountInfo(Integer uuid) {
        KtsUserData userData = userDataService.getUserDataByUserIdWithSource(uuid);
        if (userData==null) {
            String warnMsg = "用户数据未找到";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        Integer userId = userData.getUserId();
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        if (ktsUsers==null) {
            String warnMsg = "用户信息未找到";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        KtsAccountSettingVo vo = new KtsAccountSettingVo();
        vo.setUserName(ktsUsers.getUsername());
        vo.setPhone(ktsUsers.getPhone());
        vo.setEmail(ktsUsers.getEmail());
        vo.setRealName(userData.getRealname());
        vo.setGender(userData.getSex().intValue());
        vo.setIdCard(userData.getIdcard());
        vo.setBirthday(userData.getBirthday());
        vo.setAvatar(userData.getAvatar());
        return BaseResponse.success(vo);
    }
}
