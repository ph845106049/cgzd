package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * @author wangnan
 * @create 2022/2/17
 */
@Slf4j
@Service
public class KtsUserServiceImpl implements KtsUserService {
    @Resource
    private KtsUsersMapper ktsUsersMapper;

    @Override
    public KtsUsers getUserById(Integer userId) {
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("id", userId);
        PageHelper.startPage(1, 1);
        List<KtsUsers> searchResult = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUsers ktsUsers = searchResult.get(0);
        return ktsUsers;
    }

    private  KtsUsers getUserByUserName(String userName){
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("username", userName);
        PageHelper.startPage(1, 1);
        List<KtsUsers> searchResult = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUsers ktsUsers = searchResult.get(0);
        return ktsUsers;
    }
    @Override
    public List<KtsUsers> getUserByIds(Collection<Integer> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return new ArrayList<>();
        }
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("id", userIds);
        //PageHelper.startPage(1, 1);
        List<KtsUsers> searchResult = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return new ArrayList<>();
        }
        return searchResult;
    }

    @Override
    public List<KtsUsers> getUsersListByPhone(Collection<String> phones) {
        if (CollectionUtils.isEmpty(phones)) {
            return new ArrayList<>();
        }
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andIn("phone", phones)
                .andIsNull("deletedAt");
        List<KtsUsers> searchResult = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return new ArrayList<>();
        }
        return searchResult;
    }

    @Override
    public KtsUsers getUsersByPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return null;
        }

        List<KtsUsers> usersListByPhone = getUsersListByPhone(Lists.newArrayList(phone));
        if (CollectionUtils.isEmpty(usersListByPhone)) {
            return null;
        }
        KtsUsers ktsUsers = usersListByPhone.get(0);
        return ktsUsers;
    }

    @Override
    public int updateUserPhoneByUserId(Integer userId, String phone) {
         final String methodName = "通过用户id更新手机号";
        if (!ObjectUtils.allNotNull(userId)) {
            String warnMsg = "存在空值参数";
               log.warn("[{}] [结束] [{}] [userId:{}] [phone:{}]", methodName,userId,phone);
            throw new NullPointerException(String.format("%s userId:%s phone:%s",warnMsg,userId,phone));
        }
        KtsUsers ktsUsers = getUserById(userId);
        ktsUsers.setPhone(phone);
        EntityUtil.setEntityUpdateDate(ktsUsers);
        int i = ktsUsersMapper.updateByPrimaryKey(ktsUsers);
        return i;
    }

    @Override
    public  BaseResponse<Boolean> updateUserNameByUserId(Integer userId, String userName) {
        final String methodName = "通过用户id更新登录名";
        if (!ObjectUtils.allNotNull(userId,userName)) {
            String warnMsg = "存在空值参数";
            log.warn("[{}] [结束] [{}] [userId:{}] [userName:{}]", methodName,userId,userName);
            throw new NullPointerException(String.format("%s userId:%s userName:%s",warnMsg,userId,userName));
        }
        //尝试通过登录名获得对应的 user对象
        KtsUsers ktsUsers = getUserByUserName(userName);
        //存在，若userId相同视为同一个用户 不做更新操作，否则用户名已被占用
        if (ktsUsers != null){
            String username = ktsUsers.getUsername();
            Integer idForUserName = ktsUsers.getId();
            if (!idForUserName.equals(userId)) {
                String warnMag = "用户名已存在";
                   log.warn("[{}] [结束] [{}] [userId:{}] [userName:{}]", methodName,warnMag,userId,userName);
                return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(),warnMag);
            }

            log.warn("[{}] [结束] [名称没有发生改变] [[originalUserId:{}] [originalUserName:{}] [userId:{}] [userName:{}]", methodName,idForUserName,username,userId,userName);
            return BaseResponse.success(Boolean.TRUE);
        }
        //更新用户名
        KtsUsers updateData = new KtsUsers();
        updateData.setId(userId);
        updateData.setUsername(userName);
        EntityUtil.setEntityUpdateDate(updateData);
        int i = ktsUsersMapper.updateByPrimaryKeySelective(updateData);
           log.info("[{}] [完成] [state:{}] [更新参数:{}] [userId:{}] [userName:{}]", methodName,i, JSONUtil.toJsonStr(updateData),userId,userName);
        return BaseResponse.success(Boolean.TRUE);
    }



}
