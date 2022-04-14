package com.cgzd.domain.account.service.impl.kts.shareimg.factroy;

import cn.hutool.core.util.RandomUtil;
import com.cgzd.domain.account.service.impl.kts.shareimg.entity.ShareImgContent;
import com.cgzd.domain.account.service.impl.kts.shareimg.service.KtsAbstractShareImgService;
import com.cgzd.domain.account.service.impl.kts.shareimg.service.KtsShareImgOneService;
import com.cgzd.domain.account.service.impl.kts.shareimg.service.KtsShareImgThreeService;
import com.cgzd.domain.account.service.impl.kts.shareimg.service.KtsShareImgTwoService;

import java.util.ArrayList;
import java.util.List;


public class KtsShareImgFactory {

    private static final List<KtsAbstractShareImgService> services;

    static {
        services = new ArrayList<>();
        KtsShareImgOneService one = new KtsShareImgOneService();
        KtsShareImgTwoService two = new KtsShareImgTwoService();
        KtsShareImgThreeService three = new KtsShareImgThreeService();
        services.add(one);
        services.add(two);
        services.add(three);
    }

    private static KtsAbstractShareImgService getRandomService() {
        int size = services.size();
        int num = RandomUtil.randomInt(100);
        return services.get(num % size);
    }

    public static byte[] generate(ShareImgContent content) {
        KtsAbstractShareImgService service = getRandomService();
        return service.generate(content);
    }

}
