package com.cgzd.domain.account.component.kts;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author wangnan
 * @create 2022/3/14
 */
@Slf4j
@Component
public class KtsOrgComponent {

    /**
     * 根据id获得机构名称
     * @param orgId
     * @return
     */
    public String getOrgName(Integer orgId){
        return String.format("mockOrgName-%s",orgId);
    }
}
