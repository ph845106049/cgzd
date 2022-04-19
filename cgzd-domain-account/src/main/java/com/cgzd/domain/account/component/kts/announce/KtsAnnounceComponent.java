package com.cgzd.domain.account.component.kts.announce;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.vo.PageResult;
import com.cgzd.common.account.vo.kts.announcement.AnnouncementApplyVo;
import com.cgzd.common.account.vo.kts.announcement.AnnouncementVo;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.RedisComponent;
import com.cgzd.domain.account.component.SmsComponent;
import com.cgzd.domain.account.component.TransactionCommitHandlerComponent;
import com.cgzd.domain.account.component.kts.KtsNotificationsComponent;
import com.cgzd.domain.account.component.mq.producer.kts.KtsNotificationPublishedProducer;
import com.cgzd.domain.account.component.mq.producer.kts.message.KtsNotificationPublishedMessage;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.constants.PoolBeanNameKey;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.entity.kts.announce.KtsAnnounce;
import com.cgzd.domain.account.entity.kts.announce.KtsAnnounceApplies;
import com.cgzd.domain.account.mapper.kts.announce.KtsAnnounceAppliesMapper;
import com.cgzd.domain.account.mapper.kts.announce.KtsAnnounceMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.BaseResponseUtil;
import com.cgzd.domain.account.util.Commons;
import com.cgzd.domain.account.util.DateUtil;
import com.cgzd.domain.account.util.EntityUtil;
import com.cgzd.domain.account.util.ExecutorPoolUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * 教育心理云
 * 公告活动报名
 *
 * @author wangnan
 * @create 2022/3/28
 */
@Slf4j
@Component
public class KtsAnnounceComponent {
    @Resource
    private KtsAnnounceMapper ktsAnnounceMapper;
    @Resource
    private KtsAnnounceAppliesMapper ktsAnnounceAppliesMapper;
    //组件层不该调用service层，临时借用后面调整
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private KtsUserService ktsUserService;
    @Resource
    private KtsNotificationsComponent notificationsComponent;
    @Resource
    private KtsNotificationPublishedProducer publishedProducer;
    @Resource
    private TransactionCommitHandlerComponent transactionCommitHandlerComponent;
    @Resource
    private RedisComponent redisComponent;
    @Resource
    private SmsComponent smsComponent;

    @Resource(name = PoolBeanNameKey.KTS_NOTIFY_POOL)
    private Executor notifyExecutor;
    @Resource(name = PoolBeanNameKey.KTS_SMS_POOL)
    private Executor smsExecutor;
    private ExecutorPoolUtil smsExecutorPoolUtil;
    private ExecutorPoolUtil notifyExecutorPoolUtil;
    // 活动开始前通知
    private final static String smsTemplateCode = "SMS_237200555";
    @PostConstruct
    public void init(){
        smsExecutorPoolUtil = new ExecutorPoolUtil(smsExecutor);
        notifyExecutorPoolUtil = new ExecutorPoolUtil(notifyExecutor);
    }

    private  Page<KtsAnnounce> queryAnnounceList(Date queryStartBegin, Integer pageNum, Integer pageSize) {
         final String methodName = "查询活动列表";
        Example example = new Example(KtsAnnounce.class);
        Date nowDate = new Date();
        Example.Criteria criteria = example.createCriteria();
        //查询条件，查询即将开始的活动  queryStartBegin>=startTime<nowDate
        criteria.andGreaterThan("startTime",nowDate);
        criteria.andLessThanOrEqualTo("startTime",queryStartBegin);

        criteria.andGreaterThan("endTime",queryStartBegin);
        criteria.andEqualTo("type","activity");
        Page<KtsAnnounce> page = PageHelper.startPage(pageNum, pageSize);
        List<KtsAnnounce> ktsAnnounces = ktsAnnounceMapper.selectByExample(example);
        int resultSize = Commons.getCollectionSize(page.getResult());
        log.info("[{}] [完成] [total:{}] [resultSize:{}] [queryStartBegin:{}] [queryStartBeginFormat:{}] [pageNum:{}] [pageSize:{}]",
                methodName,page.getTotal(),resultSize,queryStartBegin.getTime(), DateUtil.parseDateToStrDefFormat(queryStartBegin), pageNum,pageSize);
        return page;
    }

    private Page<KtsAnnounceApplies> queryAppliesList(Integer announceId,Integer pageNum, Integer pageSize) {
         final String methodName = "根据公告id获得报名人数";
        Example example = new Example(KtsAnnounceApplies.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("announceId",announceId);
        Page<KtsAnnounceApplies> page = PageHelper.startPage(pageNum, pageSize);
        ktsAnnounceAppliesMapper.selectByExample(example);
        int resultSize = Commons.getCollectionSize(page.getResult());
        log.info("[{}] [完成] [total:{}] [resultSize:{}] [announceId:{}] [pageNum:{}] [pageSize:{}]",
                   methodName,page.getTotal(),resultSize,announceId,pageNum,pageSize);
        return page;
    }

    /**
     * 活动开始前N小时短信提醒
     *  消息： 您报名的XXX活动将在N小时后开始，请准时参加
     * @param date
     * @param hours
     */
    public void taskSmsRemind(Date date, final Integer hours) {
         final String methodName = "活动开始前N小时短信提醒";
        Date queryStartBegin = DateUtil.addHour(date, hours);
        long maxInterval = TimeUnit.MILLISECONDS.convert(15, TimeUnit.MINUTES);
           log.info("[{}] [date:{}] [queryStartBegin:{}] [hours:{}]", methodName,date.getTime(),queryStartBegin.getTime(),hours);
        Commons.pageForeach((pageNum, pageSize) -> {
            Page<KtsAnnounce> page = queryAnnounceList(queryStartBegin,  pageNum, pageSize);
            return page;
        }, pageResponse -> {
            List<KtsAnnounce> searchDataList = pageResponse.getResult();
            if (CollectionUtils.isNotEmpty(searchDataList)) {
                searchDataList.forEach(item->{
                    Date startTime = item.getStartTime();
                    Date endTime = item.getEndTime();
                    Integer announceId = item.getId();
                    String title = item.getTitle();
                    Byte isApply = item.getIsApply();
                    long interval =Math.abs(startTime.getTime()-queryStartBegin.getTime());
                    if (interval >= maxInterval) {
                        log.warn("[{}] [丢弃] [活动开始时间间隔大于阈值] [announceId:{}] [title:{}] [startTime:{}] [startTimeFormat:{}] [queryStartBegin:{}] [maxInterval:{}]",
                                methodName, announceId, title, startTime.getTime(),
                                DateUtil.parseDateToStrDefFormat(startTime),  queryStartBegin.getTime(), maxInterval);
                        return;
                    }
                    notifyExecutorPoolUtil.execute(methodName, () -> {
                        log.info("[{}] [发送站内消息] [announceId:{}] [title:{}] [isApply:{}] [startTime:{}]", methodName, announceId, title, isApply,
                                DateUtil.parseDateToStrDefFormat(startTime), DateUtil.parseDateToStrDefFormat(endTime));
                        sendSms(announceId, hours, startTime,title);
                    });
                });
            }
            return CollectionUtils.isNotEmpty(searchDataList);
        }, 1, 100);
    }

    /**
     * 活动开始前N小时站内通知
     *  消息：活动24小时前的站内消息是：  "您报名的xxx活动将在24小时后开始，请准时参加"
     * @param date
     * @param hours
     */
    public void taskNotifyRemind(Date date, Integer hours) {
         final String methodName = "活动开始前N小时站内通知";
        Date queryStartBegin = DateUtil.addHour(date, hours);
        long maxInterval = TimeUnit.MILLISECONDS.convert(15, TimeUnit.MINUTES);
        log.info("[{}] [date:{}] [queryStartBegin:{}] [hours:{}]", methodName,date.getTime(),queryStartBegin.getTime(),hours);
        Commons.pageForeach((pageNum, pageSize) -> {
            Page<KtsAnnounce> page = queryAnnounceList(queryStartBegin,  pageNum, pageSize);
            return page;
        }, pageResponse -> {
            List<KtsAnnounce> searchDataList = pageResponse.getResult();
            if (CollectionUtils.isNotEmpty(searchDataList)) {
                searchDataList.forEach(item->{
                    Date startTime = item.getStartTime();
                    Date endTime = item.getEndTime();
                    Integer announceId = item.getId();
                    String title = item.getTitle();
                    Byte isApply = item.getIsApply();
                    long interval =Math.abs(startTime.getTime()-queryStartBegin.getTime());
                    if (interval >= maxInterval) {
                        log.warn("[{}] [丢弃] [活动开始时间间隔大于阈值] [announceId:{}] [title:{}] [startTime:{}] [startTimeFormat:{}] [queryStartBegin:{}] [maxInterval:{}]",
                                methodName, announceId, title, startTime.getTime(), DateUtil.parseDateToStrDefFormat(startTime),  queryStartBegin.getTime(), maxInterval);
                        return;
                    }
                    notifyExecutorPoolUtil.execute(methodName, () -> {
                        log.info("[{}] [发送站内消息] [announceId:{}] [title:{}] [isApply:{}] [startTime:{}]", methodName, announceId, title, isApply,
                                DateUtil.parseDateToStrDefFormat(startTime), DateUtil.parseDateToStrDefFormat(endTime));
                        sendNotify(announceId, hours, startTime);
                    });
                });
            }
            return CollectionUtils.isNotEmpty(searchDataList);
        }, 1, 100);
    }

    private void sendSms(final Integer announceId,Integer hours,  Date startTime,String title){
        final String methodName = "发送活动前N小时短信通知";
        Commons.pageForeach((pageNum, pageSize)->{
            Page<KtsAnnounceApplies> page = queryAppliesList(announceId, pageNum, pageSize);
            return page;
        }, pageResponse->{
            List<KtsAnnounceApplies> result = pageResponse.getResult();
            if(CollectionUtils.isEmpty(result)){
                return false;
            }
            result.forEach(applies->{
                Integer uuid = applies.getUuid();
                String phoneNumber = applies.getPhoneNumber();
                String key = format("sms3hourBefore:announceId:%s:uuid:%s", announceId, uuid);
                String wrapperPrefixKey = redisComponent.getWrapperPrefixKey(key);
                boolean set = redisComponent.setIfAbsent(wrapperPrefixKey, "set", 1, TimeUnit.DAYS);
                if (!set) {
                    log.warn("[{}] [忽略] [重复发送] [wrapperPrefixKey:{}]", methodName,wrapperPrefixKey);
                    return ;
                }

                if (StringUtils.isEmpty(phoneNumber)) {
                    log.warn("[{}] [报名表手机号为空] [尝试从users表获得手机号]  [wrapperPrefixKey:{}]", methodName,wrapperPrefixKey);
                    String phone = userDataService.getPhoneByUuid(uuid);
                    if (StringUtils.isEmpty(phone)) {
                        log.warn("[{}] [忽略] [尝试从users表获得手机号] [手机号为空]  [wrapperPrefixKey:{}]", methodName,wrapperPrefixKey);
                        return;
                    }
                    phoneNumber = phone;
                    return ;
                }
                Map<String, String> paramMap = new HashMap<>();
                paramMap.put("title", title);
                paramMap.put("hour", "3");
                smsComponent.sendForKts(phoneNumber,JSONUtil.toJsonStr(paramMap),smsTemplateCode);
                log.info("[{}] [活动名:{}] [startTime:{}] [paramMap:{}]",
                        methodName,title,  DateUtil.parseDateToStrDefFormat(startTime),
                        JSONUtil.toJsonStr(paramMap));
            });
            return true;
        },1,100);
    }
    private void sendNotify(final Integer announceId,Integer hours,  Date startTime){
         final String methodName = "发送活动站内消息活动前N小时";
        Commons.pageForeach((pageNum, pageSize)->{
               log.info("[{}] [请求参数] [announceId:{}] [pageNum:{}] [pageSize:{}]", methodName,announceId,pageNum,pageSize);
            Page<KtsAnnounceApplies> page = queryAppliesList(announceId, pageNum, pageSize);
            return page;
        }, pageResponse->{

            List<KtsAnnounceApplies> result = pageResponse.getResult();
            if(CollectionUtils.isEmpty(result)){
                   log.warn("[{}] [结束] [结果集为空] [announceId:{}]", methodName,announceId);
                return false;
            }
            result.forEach(item->{
                String notifId = item.getNotifId();
                Integer uuid = item.getUuid();

                String key = format("24hourBefore:announceId:%s:uuid:%s", announceId, uuid);
                String wrapperPrefixKey = redisComponent.getWrapperPrefixKey(key);
                boolean set = redisComponent.setIfAbsent(wrapperPrefixKey, "set", 1, TimeUnit.DAYS);
                if (!set) {
                       log.warn("[{}] [忽略] [重复发送] [wrapperPrefixKey:{}]", methodName,wrapperPrefixKey);
                        return ;
                }
                KtsNotificationsComponent.KtsNotificationsInfo notificationsInfo = notificationsComponent.getById(notifId);
                if (notificationsInfo == null) {
                        log.warn("[{}] [结束] [通知消息未获得] [notifId:{}] [uuid:{}] [announceId:{}]",
                                methodName,notifId,uuid,announceId);
                    return ;
                }
                KtsNotificationsComponent.DataBase dataInfo = notificationsInfo.getDataInfo();
                String title = dataInfo.getTitle();
                // 消息：活动24小时前的站内消息是：  "您报名的xxx活动将在24小时后开始，请准时参加
                String msg = String.format("您报名的%s活动将在24小时后开始，请准时参加",title);
                KtsNotificationPublishedMessage message = createKtsNotificationPublishedMessage(uuid,dataInfo,msg);
                SendResult sendResult = publishedProducer.syncSend(message);
                   log.info("[{}] [活动名:{}] [startTime:{}] [sendResult:{}] [message:{}]",
                           methodName,title,  DateUtil.parseDateToStrDefFormat(startTime),
                           JSONUtil.toJsonStr(sendResult),JSONUtil.toJsonStr(message));
            });
            return true;
        },1,100);
    }

    /**
     * 申请报名
     * @param uuid
     * @param source
     * @param notificationId
     */
    @KtsTransactional
    public BaseResponse<Boolean> applies(Integer uuid, String source, String notificationId) {
         final String methodName = "教育心理云H5报名组件";
        KtsUserDataBaseInfoVo userData = userDataService.getUserDataBaseInfoByUuids(uuid);
        if (userData == null) {
            String warnMsg = "未获得用户信息";
                  log.warn("[{}] [结束] [{}] [uuid:{}] [source:{}] [notificationId:{}]", methodName,warnMsg,uuid,source,notificationId);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        KtsUserDataBaseInfoVo dataBaseInfoVo = userDataService.getUserDataBaseInfoByUuids(uuid);
        Integer userId = dataBaseInfoVo.getUserId();
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        String phone = ktsUsers.getPhone();
        KtsNotificationsComponent.KtsNotificationsInfo notificationsInfo = notificationsComponent.getById(notificationId);
        KtsNotificationsComponent.DataBase dataInfo = notificationsInfo.getDataInfo();
        Integer announceId = dataInfo.getTarget_id();
        KtsAnnounce ktsAnnounce = getKtsAnnounceById(announceId);
        if (ktsAnnounce == null) {
            String warnMsg = "公告信息未找到";
            log.warn("[{}] [结束] [{}] [announceId:{}] [uuid:{}] [source:{}] [notificationId:{}]",
                    methodName, warnMsg, announceId, uuid, source, notificationId);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        BaseResponse<Boolean> validApplies = validApplies(ktsAnnounce);
        if (BaseResponseUtil.isError(validApplies)) {
            return validApplies;
        }
        KtsAnnounceApplies applies = getApplies(uuid, announceId);
        if (applies != null) {
            Integer appliesId = applies.getId();
            log.info("[{}] [完成] [已报名] [appliesId:{}] [announceId:{}] [uuid:{}] [source:{}] [notificationId:{}]",
                    methodName,appliesId,announceId,uuid,source,notificationId);

            return BaseResponse.success(true);
        }

        int appliesId = saveApplies(notificationId, uuid, announceId, phone, userData);
        updateAnnounceTotalNum(announceId,1);
           log.info("[{}] [完成] [appliesId:{}] [announceId:{}] [uuid:{}] [source:{}] [notificationId:{}]", methodName,appliesId,announceId,uuid,source,notificationId);
        //发送通知MQ
        transactionCommitHandlerComponent.handle(()->{
            String msg = String.format("您已成功报名%s活动", dataInfo.getTitle());
            KtsNotificationPublishedMessage message = createKtsNotificationPublishedMessage(uuid,dataInfo,msg);
            SendResult sendResult = publishedProducer.syncSend(message);
            log.info("[{}] [通过通知MQ发送报名成功MQ] [sendResult:{}] [message:{}]", methodName,JSONUtil.toJsonStr(sendResult),JSONUtil.toJsonStr(message));
        },methodName);
        return BaseResponse.success(true);
    }

    /**
     * 创建MQ消息体
     * @param uuid
     * @param dataInfo
     * @return
     */
    private KtsNotificationPublishedMessage createKtsNotificationPublishedMessage(final Integer uuid, final KtsNotificationsComponent.DataBase dataInfo,String msg) {
        KtsNotificationPublishedMessage message = KtsNotificationPublishedMessage.generatorMessage();
        KtsNotificationPublishedMessage.MessageNotifyDtoDTO messageNotifyDtoDTO = new KtsNotificationPublishedMessage.MessageNotifyDtoDTO();
        KtsNotificationsComponent.DataBase.OtherData other_data = dataInfo.getOther_data();
        messageNotifyDtoDTO.setTargetId(dataInfo.getTarget_id());
        if (Objects.nonNull(other_data)) {
            KtsNotificationPublishedMessage.MessageNotifyDtoDTO.MessageOtherDataDTO messageOtherDataDTO = new KtsNotificationPublishedMessage.MessageNotifyDtoDTO.MessageOtherDataDTO();

            messageOtherDataDTO.setId(other_data.getId());
            messageOtherDataDTO.setIsJump(other_data.getIs_jump());

            messageNotifyDtoDTO.setOtherData(messageOtherDataDTO);
            messageNotifyDtoDTO.setIsJump(other_data.getIs_jump());
        }
        messageNotifyDtoDTO.setTargetType(dataInfo.getTarget_type());
        messageNotifyDtoDTO.setTitle(msg);
        messageNotifyDtoDTO.setContent(dataInfo.getContent());
        messageNotifyDtoDTO.setCover(dataInfo.getCover());
        messageNotifyDtoDTO.setCreatedAt(dataInfo.getCreated_at());

        message.setNotifyDto(messageNotifyDtoDTO);
        message.setNotifiableId(uuid);
        return message;
    }
    private BaseResponse<Boolean> validApplies(KtsAnnounce ktsAnnounce){
         final String methodName = "判断能否报名";
        Integer announceId = ktsAnnounce.getId();
        String type = ktsAnnounce.getType();
        Byte isApply = ktsAnnounce.getIsApply();
        String status = ktsAnnounce.getStatus();
        if("news".equals(type)
                || isApply.intValue()==0
                || !"published".equals(status)){
            String warnMsg = "此公告禁止报名";
               log.warn("[{}] [结束] [{}] [announceId:{}] [type:{}] [isApply:{}] [status:{}]", methodName,warnMsg,announceId,type,isApply,status);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        Date endTime = ktsAnnounce.getEndTime();
        Date currentDate = new Date();
        if (endTime != null && endTime.before(currentDate)) {
            String warnMsg = "报名活动时间已截止";
            log.warn("[{}] [结束] [{}] [announceId:{}] [currentDate:{}]", methodName,warnMsg,announceId, DateUtil.dateTimeFormatYyyyMmDdHhMiSss(endTime));
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }

        Integer applyLimit = ktsAnnounce.getApplyLimit();
        Integer totalNum = ktsAnnounce.getTotalNum();
        if(applyLimit != null && applyLimit > 0){
            if (totalNum + 1 > applyLimit) {
                String warnMsg = "名额已满";
                log.warn("[{}] [结束] [{}] [announceId:{}] [applyLimit:{}] [totalNum:{}]", methodName,warnMsg,announceId, applyLimit,totalNum);
                return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
            }
        }
        log.info("[{}] [完成] [通过] [announceId:{}]", methodName,announceId);
        return BaseResponse.success();
    }

    /**
     * 保存报名信息
     * @param notificationId
     * @param uuid
     * @param announceId
     * @param phone
     * @param userDataBaseInfoVo
     * @return  返回报名记录id
     */
    private int saveApplies(String notificationId, Integer uuid, Integer announceId, String phone, KtsUserDataBaseInfoVo userDataBaseInfoVo) {
        KtsAnnounceApplies applies = new KtsAnnounceApplies();
        String realName = userDataBaseInfoVo.getRealName();
        String nickName = userDataBaseInfoVo.getNickName();
        applies.setAnnounceId(announceId);
        applies.setUuid(uuid);
        applies.setRealname(realName);
        applies.setNickname(nickName);
        applies.setPhoneNumber(phone);
        applies.setNotifId(notificationId);
        EntityUtil.setEntityCreateUpdateDate(applies);
        int i = ktsAnnounceAppliesMapper.insertSelective(applies);
        Integer id = applies.getId();
        return id;
    }

    private void updateAnnounceTotalNum(Integer announceId,int count) {

        int i = ktsAnnounceMapper.computerAppliesTotal(announceId, count);
    }

    private KtsAnnounce getKtsAnnounceById(Integer id) {
        KtsAnnounce ktsAnnounce = ktsAnnounceMapper.selectByPrimaryKey(id);
        return ktsAnnounce;
    }

    private KtsAnnounceApplies getApplies(Integer uuid, Integer announceId) {
        Example example = new Example(KtsAnnounceApplies.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("uuid",uuid);
        criteria.andEqualTo("announceId",announceId);
        PageHelper.startPage(1,1);
        List<KtsAnnounceApplies> list = ktsAnnounceAppliesMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    /**
     * 根据id批量获得公告信息
     * @param ids
     * @return
     */
    private List<KtsAnnounce> getListByIds(Collection<Integer> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }
        Example example = new Example(KtsAnnounce.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("id", ids);
        List<KtsAnnounce> ktsAnnounces = ktsAnnounceMapper.selectByExample(example);
        return ktsAnnounces;
    }

    private List<AnnouncementApplyVo> convertAnnouncementApplyVoList(List<KtsAnnounceApplies> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<AnnouncementApplyVo> result = new ArrayList<>(list.size());
        for (KtsAnnounceApplies applies : list) {
            AnnouncementApplyVo applyVo = convertAnnouncementApplyVo(applies);
            result.add(applyVo);
        }
        return result;
    }

    private AnnouncementApplyVo convertAnnouncementApplyVo(KtsAnnounceApplies ktsAnnounceApplies) {

        AnnouncementVo announcementVo = new AnnouncementVo();
        announcementVo.setId(ktsAnnounceApplies.getAnnounceId());

        AnnouncementApplyVo applyVo = new AnnouncementApplyVo();
        applyVo.setId(ktsAnnounceApplies.getId());
        applyVo.setNotif_id(ktsAnnounceApplies.getNotifId());
        applyVo.setAnnouncement(announcementVo);
        applyVo.setCreated_at(ktsAnnounceApplies.getCreatedAt());
        return applyVo;
    }

    /**
     *我的报名列表
     * @param uuid
     * @param pageNum
     * @param pageSize
     * @return
     */
    public BaseResponse<PageResult<AnnouncementApplyVo>> listApplies(Integer uuid,Integer pageNum,Integer pageSize){
         final String methodName = "我的报名列表";
        Page<KtsAnnounceApplies> page = PageHelper.startPage(pageNum, pageSize, "id desc");
        List<KtsAnnounceApplies> appliesListByUuid = new ArrayList<>();
        try {
               log.info("[{}] [请求参数] [uuid:{}}] [pageNumL{}] [pageSize:{}]", methodName,uuid, pageNum, pageSize);
            appliesListByUuid = ktsAnnounceAppliesMapper.getAppliesListByUuid(uuid);

        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [uuid:%s] [pageNum:%s] [pageSize:%s]", methodName, uuid, pageNum, pageSize);
            log.error(errorMsg, e);
        }
        long total = page.getTotal();
        List<Integer> announceIdList = appliesListByUuid.stream().map(KtsAnnounceApplies::getAnnounceId).collect(Collectors.toList());
        List<KtsAnnounce> ktsAnnounces = getListByIds(announceIdList);
        Map<Integer, KtsAnnounce> announceMap = ktsAnnounces.stream().collect(Collectors.toMap(KtsAnnounce::getId, Function.identity(), (o, n) -> o));
        List<AnnouncementApplyVo> announcementApplyVos = convertAnnouncementApplyVoList(appliesListByUuid);
        for (AnnouncementApplyVo announcementApplyVo : announcementApplyVos) {
            AnnouncementVo announcement = announcementApplyVo.getAnnouncement();
            Integer announcementId = announcement.getId();
            KtsAnnounce ktsAnnounce = announceMap.get(announcementId);
            if (Objects.nonNull(ktsAnnounce)) {
                announcement.setTitle(ktsAnnounce.getTitle());
                announcement.setCover(ktsAnnounce.getCover());
                announcement.setContent(ktsAnnounce.getContent());
                announcement.setCreated_at(ktsAnnounce.getCreatedAt());
            }

        }
        PageResult<AnnouncementApplyVo> resultPage = new PageResult<>();
        resultPage.setPageDataList(announcementApplyVos);
        resultPage.setTotal(total);
           log.info("[{}] [完成] []resultPage:{}] [uuid:{}}] [pageNumL{}] [pageSize:{}]", methodName, JSONUtil.toJsonStr(resultPage),uuid, pageNum, pageSize);
        return BaseResponse.success(resultPage);
    }

}
