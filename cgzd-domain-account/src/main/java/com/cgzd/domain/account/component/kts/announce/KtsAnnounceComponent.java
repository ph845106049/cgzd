package com.cgzd.domain.account.component.kts.announce;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsNotificationsComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.entity.kts.announce.KtsAnnounce;
import com.cgzd.domain.account.entity.kts.announce.KtsAnnounceApplies;
import com.cgzd.domain.account.mapper.kts.announce.KtsAnnounceAppliesMapper;
import com.cgzd.domain.account.mapper.kts.announce.KtsAnnounceMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.List;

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

    /**
     * 申请报名
     * @param userId
     * @param source
     * @param notificationId
     */
    @KtsTransactional
    public BaseResponse<Boolean> applies(Integer userId, String source, String notificationId) {
         final String methodName = "教育心理云H5报名组件";
        KtsUserDataBaseInfoVo userData = userDataService.getUserDataBaseInfoByUserId(userId, source);
        if (userData == null) {
            String warnMsg = "未获得用户信息";
                  log.warn("[{}] [结束] [{}] [userId:{}] [source:{}] [notificationId:{}]", methodName,warnMsg,userId,source,notificationId);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        Integer uuid = userData.getUuid();
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        String phone = ktsUsers.getPhone();
        KtsNotificationsComponent.KtsNotificationsInfo notificationsInfo = notificationsComponent.getById(notificationId);
        KtsNotificationsComponent.DataBase dataInfo = notificationsInfo.getDataInfo();
        Integer announceId = dataInfo.getTarget_id();
        KtsAnnounceApplies applies = getApplies(uuid, announceId);
        if (applies != null) {
            Integer appliesId = applies.getId();
            log.info("[{}] [完成] [已报名] [appliesId:{}] [announceId:{}] [userId:{}] [source:{}] [notificationId:{}]",
                    methodName,appliesId,announceId,userId,source,notificationId);
            return BaseResponse.success(true);
        }
       // KtsAnnounce ktsAnnounce = getKtsAnnounceById(announceId);
        int appliesId = saveApplies(notificationId, uuid, announceId, phone, userData);
        updateAnnounceTotalNum(announceId,1);
           log.info("[{}] [完成] [appliesId:{}] [announceId:{}] [userId:{}] [source:{}] [notificationId:{}]", methodName,appliesId,announceId,userId,source,notificationId);
        return BaseResponse.success(true);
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
}
