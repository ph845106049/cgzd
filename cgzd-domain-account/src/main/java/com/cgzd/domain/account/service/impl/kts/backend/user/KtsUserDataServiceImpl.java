package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.UserDataBaseInfoSearchDto;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/2/14
 */
@Slf4j
@Service
public class KtsUserDataServiceImpl implements KtsUserDataService {
    @Resource
    private KtsUsersMapper ktsUsersMapper;
    @Resource
    private KtsUserDataMapper ktsUserDataMapper;

    @Override
    public List<KtsUserDataBaseInfoVo> getUserDataBaseInfoListByIdCard(Collection<Integer> uuids) {
         final String methodName = "教育心理云-通过uuid批量获得用户基本信息";
        if (CollectionUtils.isEmpty(uuids)) {
               log.warn("[{}] [结束] [参数为空]", methodName);
            return new ArrayList<>();
        }
        int uuidSize = uuids.size();
        UserDataBaseInfoSearchDto searchDto = new UserDataBaseInfoSearchDto();
        searchDto.setUuids(uuids);
        List<KtsUserData> ktsUserData = getUserDataListByIdCard(searchDto);
        if (CollectionUtils.isEmpty(ktsUserData)) {
               log.warn("[{}] [结束] [userData数据为空] [uuids:{}]", methodName, JSONUtil.toJsonStr(uuids));
            return new ArrayList<>();
        }
        List<Integer> userIdList = ktsUserData.stream().map(KtsUserData::getUserId).collect(Collectors.toList());
        Map<Integer, KtsUserData> userDataMapByUserId = ktsUserData.stream().collect(Collectors.toMap(KtsUserData::getUserId, Function.identity(), (o, n) -> o));
        Map<Integer, KtsUsers> UserMap =new HashMap<>();
        List<KtsUsers> ktsUsers = getUserListByIdCard(userIdList);
        if (CollectionUtils.isEmpty(ktsUsers)) {
            log.warn("[{}] [结束] [users数据为空] [userIdList:{}] [uuids:{}]", methodName, JSONUtil.toJsonStr(userIdList), JSONUtil.toJsonStr(uuids));
            return new ArrayList<>();
        }
        UserMap=  ktsUsers.stream().collect(Collectors.toMap(KtsUsers::getId, Function.identity(), (o, n) -> o));
        List<KtsUserDataBaseInfoVo> dataBaseInfoList = new ArrayList<>(uuidSize);
        for (KtsUserData ktsUserDataItem : ktsUserData) {
            Integer userId = ktsUserDataItem.getUserId();
            KtsUserData ktsUserDataValue = userDataMapByUserId.get(userId);
            KtsUsers ktsUsersValue = UserMap.get(userId);
            KtsUserDataBaseInfoVo baseInfoVo =createKtsUserDataBaseInfoVo(ktsUsersValue,ktsUserDataValue);
            dataBaseInfoList.add(baseInfoVo);
        }

        return dataBaseInfoList;
    }


    @Override
    public KtsUserData getUserDataByUuid(Integer userDataId) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("uuid", userDataId);
        PageHelper.startPage(1, 1);
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUserData ktsUserData = searchResult.get(0);
        return ktsUserData;
    }

    /**
     * 根据userId查询userData数据
     * **/
    @Override
    public KtsUserDataBaseInfoVo getUserDataByUserId(Integer userId,String source) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("userId", userId);
        criteria.andEqualTo("status", 1);
        criteria.andEqualTo("source",source);
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUserDataBaseInfoVo userDataBaseInfoVo=new KtsUserDataBaseInfoVo();
        KtsUserData ktsUserData = searchResult.get(0);
        userDataBaseInfoVo.setUuid(ktsUserData.getUuid());
        userDataBaseInfoVo.setNickName(ktsUserData.getNickname());
        userDataBaseInfoVo.setRealName(ktsUserData.getRealname());
        return userDataBaseInfoVo;
    }

    @Override
    public BaseResponse<Boolean> editStatus(Integer uuid, boolean status) {
        KtsUserData ktsUserData = getUserDataByUuid(uuid);
        if (ktsUserData == null) {
            String warnMsg = String.format("%s用户信息不存在", uuid);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        KtsUserData update = new KtsUserData();
        update.setUuid(uuid);
        update.setStatus(status);
        EntityUtil.setEntityUpdateDate(update);
        int i = ktsUserDataMapper.updateByPrimaryKeySelective(update);
        return BaseResponse.success(true);
    }

    private KtsUserDataBaseInfoVo createKtsUserDataBaseInfoVo(KtsUsers ktsUsers,KtsUserData ktsUserData){
        Integer userId = ktsUserData.getUserId();
        KtsUserDataBaseInfoVo baseInfoVo = new KtsUserDataBaseInfoVo();
        baseInfoVo.setUuid(userId);
        if (ktsUsers != null) {
            String nickname = ktsUsers.getNickname();
            baseInfoVo.setNickName(nickname);
        }
        baseInfoVo.setRealName(ktsUserData.getRealname());
        baseInfoVo.setAvatar(ktsUserData.getAvatar());
        baseInfoVo.setOfficeId(ktsUserData.getOfficeId());
        baseInfoVo.setOfficeTreePath(ktsUserData.getOfficeTreePath());
        return baseInfoVo;
    }
    private List<KtsUserData> getUserDataListByIdCard(UserDataBaseInfoSearchDto searchDto) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        Collection<String> idCards = searchDto.getIdCards();
        Collection<Integer> uuids = searchDto.getUuids();
        if (CollectionUtils.isNotEmpty(idCards)) {
            criteria.andIn("idcard", idCards);
        }

        if (CollectionUtils.isNotEmpty(uuids)) {
            criteria.andIn("uuid", uuids);
        }
        criteria.andIsNull("deletedAt");
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return new ArrayList<>();
        }
        return searchResult;
    }
    private List<KtsUsers> getUserListByIdCard(Collection<Integer> ids) {
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
            criteria.andIn("id", ids);

        criteria.andIsNull("deletedAt");
        List<KtsUsers> searchResult = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return new ArrayList<>();
        }
        return searchResult;
    }
}
