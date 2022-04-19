package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.domain.account.entity.kts.KtsUserCards;
import com.cgzd.domain.account.mapper.kts.KtsUserCardsMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserCardsService;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/4/11
 */
@Service
@Slf4j
public class KtsUserCardsServiceImpl implements KtsUserCardsService {
    @Resource
    private KtsUserCardsMapper ktsUserCardsMapper;
    @Override
    public List<KtsUserCards> getKtsUserCardsListByIds(Collection<Integer> uuidList) {
        final String methodName = "根据uuid批量获得userCards信息";
        Example where = new Example(KtsUserCards.class);
        Example.Criteria criteria = where.createCriteria();
        criteria.andIn("uuid", uuidList);
        try {
            log.info("[{}] [请求参数] [uuidList:{}]", methodName, JSONUtil.toJsonStr(uuidList));
            List<KtsUserCards> searchList = ktsUserCardsMapper.selectByExample(where);
            log.info("[{}] [完成] [searchList:{}] [uuidList:{}]", methodName, JSONUtil.toJsonStr(searchList), JSONUtil.toJsonStr(uuidList));
            return searchList;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [uuidList:%s]", methodName, JSONUtil.toJsonStr(uuidList));
            log.error(errorMsg, e);
        }
        return null;
    }

    @Override
    public KtsUserCards getKtsUserCardsById(Integer uuid) {
        final String methodName = "根据uuid获得userCards";
        log.info("[{}] [请求参数] [uuid:{}]", methodName, uuid);
        List<KtsUserCards> userCardsList = getKtsUserCardsListByIds(Lists.newArrayList(uuid));
        if (CollectionUtils.isEmpty(userCardsList)) {
            log.warn("[{}] [结束] [查询结果为空] [uuid:{}]", methodName, uuid);
            return null;
        }
        KtsUserCards ktsUserCards = userCardsList.get(0);
        log.info("[{}] [完成] [ktsUserCards:{}] [uuid:{}]", methodName, JSONUtil.toJsonStr(ktsUserCards), uuid);
        return ktsUserCards;
    }
}
