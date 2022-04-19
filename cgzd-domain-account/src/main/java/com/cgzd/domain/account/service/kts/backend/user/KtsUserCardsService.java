package com.cgzd.domain.account.service.kts.backend.user;

import com.cgzd.domain.account.entity.kts.KtsUserCards;

import java.util.Collection;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/4/11
 */
public interface KtsUserCardsService {

    List<KtsUserCards>  getKtsUserCardsListByIds(Collection<Integer> ids);
    KtsUserCards  getKtsUserCardsById(Integer id);
}
