package com.cgzd.domain.account.component.kts.announce;

import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.domain.account.component.kts.KtsNotificationsComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.entity.kts.announce.KtsAnnounce;
import com.cgzd.domain.account.entity.kts.announce.KtsAnnounceApplies;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.announce.KtsAnnounceAppliesMapper;
import com.cgzd.domain.account.mapper.kts.announce.KtsAnnounceMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.PageHelper;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公告和 公告活动报名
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
    public void applies(Integer userId, String source, String notificationId) {
        KtsUserDataBaseInfoVo userData = userDataService.getUserDataBaseInfoByUserId(userId, source);
        if (userData == null) {
            return;
        }
        Integer uuid = userData.getUuid();
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        String phone = ktsUsers.getPhone();
        KtsNotificationsComponent.KtsNotificationsInfo notificationsInfo = notificationsComponent.getById(notificationId);
        KtsNotificationsComponent.DataBase dataInfo = notificationsInfo.getDataInfo();
        Integer announceId = dataInfo.getTarget_id();
        KtsAnnounceApplies applies = getApplies(uuid, announceId);
        if (applies != null) {
            return ;
        }
        KtsAnnounce ktsAnnounce = getKtsAnnounceById(announceId);
        saveApplies(notificationId,uuid,announceId,phone,userData);
        updateAnnounceTotalNum(announceId,1);
    }
    private void saveApplies(String notificationId,Integer uuid,Integer announceId , String phone,KtsUserDataBaseInfoVo userDataBaseInfoVo){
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
    }

    private void updateAnnounceTotalNum(Integer announceId,int count) {

    }
    private KtsAnnounce getKtsAnnounceById(Integer id){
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
