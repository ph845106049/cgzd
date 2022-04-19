package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.UserDataBaseInfoSearchDto;
import com.cgzd.common.account.dto.kts.feign.user.UserDataSearchParam;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.TransactionCommitHandlerComponent;
import com.cgzd.domain.account.component.mq.producer.kts.KtsUserDataEventStatusDisabledProducer;
import com.cgzd.domain.account.component.mq.producer.kts.KtsUserDataEventStatusEnabledProducer;
import com.cgzd.domain.account.component.mq.producer.kts.message.UserDataEventStatusDisabledMessage;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/2/14
 */
@Slf4j
@Service
@RefreshScope
public class KtsUserDataServiceImpl implements KtsUserDataService {
    @Resource
    private KtsUsersMapper ktsUsersMapper;
    @Resource
    private KtsUserDataMapper ktsUserDataMapper;
    @Resource
    private KtsUserDataService self;
    @Resource
    private TransactionCommitHandlerComponent transactionCommitHandlerComponent;
    @Resource
    private KtsUserDataEventStatusDisabledProducer eventStatusDisabledProducer;
    @Resource
    private KtsUserDataEventStatusEnabledProducer ktsUserDataEventStatusEnabledProducer;
    @Value("${userdata.defaultAvatar}")
    private String defaultAvatar;
    @Override
    public List<KtsUserDataBaseInfoVo> getUserDataBaseInfoListByUuids(Collection<Integer> uuids) {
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
        List<Integer> userIdList = ktsUserData.stream().map(KtsUserData::getUserId).distinct().collect(Collectors.toList());
       // Map<Integer, KtsUserData> userDataMapByUserId = ktsUserData.stream().collect(Collectors.toMap(KtsUserData::getUserId, Function.identity(), (o, n) -> o));
        Map<Integer, KtsUsers> UserMap =new HashMap<>();
        List<KtsUsers> ktsUsers = getUserListByIds(userIdList);
        if (CollectionUtils.isEmpty(ktsUsers)) {
            log.warn("[{}] [结束] [users数据为空] [userIdList:{}] [uuids:{}]", methodName, JSONUtil.toJsonStr(userIdList), JSONUtil.toJsonStr(uuids));
            return new ArrayList<>();
        }
        UserMap=  ktsUsers.stream().collect(Collectors.toMap(KtsUsers::getId, Function.identity(), (o, n) -> o));
        List<KtsUserDataBaseInfoVo> dataBaseInfoList = new ArrayList<>(uuidSize);
        for (KtsUserData ktsUserDataItem : ktsUserData) {
            Integer userId = ktsUserDataItem.getUserId();
//            KtsUserData ktsUserDataValue = userDataMapByUserId.get(userId);
            KtsUsers ktsUsersValue = UserMap.get(userId);
            KtsUserDataBaseInfoVo baseInfoVo =createKtsUserDataBaseInfoVo(ktsUsersValue,ktsUserDataItem);
            dataBaseInfoList.add(baseInfoVo);
        }

        return dataBaseInfoList;
    }

    @Override
    public KtsUserDataBaseInfoVo getUserDataBaseInfoByUuids(Integer uuid) {
        List<KtsUserDataBaseInfoVo> list = self.getUserDataBaseInfoListByUuids(Lists.newArrayList(uuid));
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        KtsUserDataBaseInfoVo baseInfoVo = list.get(0);
        return baseInfoVo;
    }


    @Override
    public KtsUserData getUserDataByUserId(Integer userDataId) {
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

    @Override
    public KtsUserData getUserDataByUserIdWithSource(Integer userId, String source) {
        List<KtsUserData> dataList = getUserDataByUserIdWithSourceRange(userId, Lists.newArrayList(source));
        if (CollectionUtils.isEmpty(dataList)) {
            return null;
        }
        return dataList.get(0);
    }

    private List<KtsUserData> getUserDataByUserIdWithSourceRange(Integer userId, Collection<String> sources){
        if (userId == null || CollectionUtils.isEmpty(sources)) {
            return null;
        }
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("userId", userId);
        criteria.andIn("source", sources);

        PageHelper.startPage(1, sources.size());
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        return searchResult;
    }

    @Override
    public List<KtsUserData> getUserDataByUserIdWithSources(Integer userId, Collection<String> sources) {
        List<KtsUserData> searchResult = getUserDataByUserIdWithSourceRange(userId, sources);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        return searchResult;
    }

    /**
     * 批量获得userData
     * @param userDataIds
     * @return
     */
    private  List<KtsUserData> getUserDataListByUuids(Collection<Integer> userDataIds) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("uuid", userDataIds);
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        return searchResult;
    }
    /**
     * 根据userId查询userData数据
     * **/
    @Override
    public KtsUserDataBaseInfoVo getUserDataBaseInfoByUserId(Integer userId, String source) {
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
    public KtsUserData getUserDataBaseInfoByIdCardWithSource(String idCard, String source) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("idcard", idCard);
        criteria.andEqualTo("source",source);
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUserData userData = searchResult.get(0);
        return userData;
    }

    @Override
    public KtsUserData getUserDataBaseInfoByIdCard(String idCard) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("idcard", idCard);
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUserData userData = searchResult.get(0);
        return userData;
    }

    /**
     * 通过uuid获得手机号
     *
     * @param uuid
     * @return
     */
    @Override
    public String getPhoneByUuid(Integer uuid) {
        KtsUserData ktsUserData = getUserDataByUserId(uuid);
        if (Objects.isNull(ktsUserData)) {
            return null;
        }
        Integer userId = ktsUserData.getUserId();
        List<KtsUsers> ktsUsersList = getUserListByIds(Lists.newArrayList(userId));
        if (CollectionUtils.isEmpty(ktsUsersList)) {
            return null;
        }
        KtsUsers ktsUsers = ktsUsersList.get(0);
        String phone = ktsUsers.getPhone();
        return phone;
    }

    @Override
    public BaseResponse<Boolean> editStatus(Integer uuid, boolean status,String source) {

        return self.batchEditStatus(Lists.newArrayList(uuid), status,source);
    }

    /**
     * 批量设置状态
     *
     * @param uuids
     * @param status
     * @param source 身份
     * @return
     */
    @Override
    public BaseResponse<Boolean> batchEditStatus(Collection<Integer> uuids, boolean status, String source) {
        return self.batchEditStatus(uuids,status,Lists.newArrayList(source));
    }

    /**
     * 获得默认头像链接
     *
     * @return
     */
    @Override
    public String getDefaultAvatar() {
        return this.defaultAvatar;
    }

    @Override
    public BaseResponse<PageResult<Integer>> searchUserDataUuidByCondition(UserDataSearchParam searchParam) {
         final String methodName = "根据条件获得userDataUuid";
        Collection<String> sourceRange = searchParam.getSourceRange();
        String officeTreePath = searchParam.getOfficeTreePath();

        if (StringUtils.isEmpty(officeTreePath)) {
            PageResult<Integer> emptyPage = new PageResult<>();
            String warnMsg = "officeTreePath为空";
            log.warn("[{}] [结束] [{}] [searchParam:{}]", methodName,warnMsg,JSONUtil.toJsonStr(searchParam));
            return BaseResponse.success(emptyPage);
        }
        Example example = new Example(KtsUserData.class);
        //只返回uuid字段
        example.selectProperties("uuid");
        Example.Criteria criteria = example.createCriteria();
        if (CollectionUtils.isNotEmpty(searchParam.getSourceRange())) {
            criteria.andIn("source",sourceRange);
        }
        criteria.andLike("officeTreePath",officeTreePath.concat("%"));
        try {
            Page<KtsUserData> page = PageHelper.startPage(searchParam.getPageNum(), searchParam.getPageSize(), "uuid asc");
            List<KtsUserData> ktsUserData = ktsUserDataMapper.selectByExample(example);
            long total = page.getTotal();
            List<Integer> uuidList = ktsUserData.stream().map(KtsUserData::getUuid).collect(Collectors.toList());
            PageResult<Integer> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setPageDataList(uuidList);
               log.info("[{}] [完成] [pageResult:{}] [searchParam:{}]",
                       methodName,JSONUtil.toJsonStr(pageResult),JSONUtil.toJsonStr(searchParam));

            return BaseResponse.success(pageResult);
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [searchParam:%s]", methodName,JSONUtil.toJsonStr(searchParam));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.ERROR_CODE.getCode(),"系统异常");
    }

    @Override
    @KtsTransactional
    public BaseResponse<Boolean> batchEditStatus(Collection<Integer> uuids, boolean status,Collection<String> sources) {
         final String methodName = "批量设置用户状态";
        if (CollectionUtils.isEmpty(uuids)) {
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), "批量修改教育心理云用户状态，参数uuid集合为空");
        }

        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("uuid",uuids);
        criteria.andIn("source",sources);
        KtsUserData update = new KtsUserData();
        update.setStatus(status);
        EntityUtil.setEntityUpdateDate(update);

        int i = ktsUserDataMapper.updateByExampleSelective(update, example);
        List<KtsUserData> ktsUserData = ktsUserDataMapper.selectByExample(example);
        if (i > 0) {
            if (CollectionUtils.isNotEmpty(ktsUserData)) {
                Date eventTime = new Date();
                List<UserDataEventStatusDisabledMessage> statusDisabledMessages = new ArrayList<>(ktsUserData.size());
                for (KtsUserData ktsUserDatum : ktsUserData) {
                    UserDataEventStatusDisabledMessage message = convertUserDataEventStatusDisabledMessage(ktsUserDatum,eventTime);
                    statusDisabledMessages.add(message);
                }
                if (!status) {
                    transactionCommitHandlerComponent.handle(() -> {
                        SendResult sendResult = eventStatusDisabledProducer.syncSend(statusDisabledMessages);
                        log.info("[{}] [发送MQ] [冻结事件MQ] [sendResult:{}] [message:{}]", methodName, JSONUtil.toJsonStr(sendResult), JSONUtil.toJsonStr(statusDisabledMessages));
                    }, methodName);
                } else {
                    transactionCommitHandlerComponent.handle(() -> {
                        SendResult sendResult = ktsUserDataEventStatusEnabledProducer.syncSend(statusDisabledMessages);
                        log.info("[{}] [发送MQ] [激活事件MQ] [sendResult:{}] [message:{}]", methodName, JSONUtil.toJsonStr(sendResult), JSONUtil.toJsonStr(statusDisabledMessages));
                    }, methodName);
                }
            }
        }
        return BaseResponse.success(true);
    }
    private UserDataEventStatusDisabledMessage convertUserDataEventStatusDisabledMessage(KtsUserData ktsUserData , Date eventTime){

        UserDataEventStatusDisabledMessage message = new UserDataEventStatusDisabledMessage();
        message.setUuid(ktsUserData.getUuid());
        message.setUserId(ktsUserData.getUserId());
        message.setSource(ktsUserData.getSource());
        message.setOfficeId(ktsUserData.getOfficeId());
        message.setOfficeTreePath(ktsUserData.getOfficeTreePath());
        message.setEventTime(eventTime);
        return message;

    }
    private KtsUserDataBaseInfoVo createKtsUserDataBaseInfoVo(KtsUsers ktsUsers,KtsUserData ktsUserData){
        Integer uuid = ktsUserData.getUuid();
        Integer userId = ktsUserData.getUserId();
        String source = ktsUserData.getSource();
        Boolean status = ktsUserData.getStatus();
        Boolean state = ktsUserData.getState();
        KtsUserDataBaseInfoVo baseInfoVo = new KtsUserDataBaseInfoVo();
        baseInfoVo.setUuid(uuid);
        baseInfoVo.setUserId(userId);
        if (ktsUsers != null) {
            String nickname = ktsUsers.getNickname();
            baseInfoVo.setNickName(nickname);
        }
        baseInfoVo.setRealName(ktsUserData.getRealname());
        baseInfoVo.setAvatar(ktsUserData.getAvatar());
        baseInfoVo.setOfficeId(ktsUserData.getOfficeId());
        baseInfoVo.setOfficeTreePath(ktsUserData.getOfficeTreePath());
        baseInfoVo.setSource(source);
        baseInfoVo.setStatus(status);
        baseInfoVo.setState(state);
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
    private List<KtsUsers> getUserListByIds(Collection<Integer> ids) {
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
