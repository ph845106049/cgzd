package com.cgzd.domain.account.component.kts;

import com.cgzd.domain.account.mapper.kts.KtsParentChildrenMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wangnan
 * @create 2022/2/16
 */
@Component
public class KtsRegionComponent {

    public static interface FillRegionInfo {
        void setRegionTreeName(String regionTreeName);
    }

    public void fillRegionName(Integer regionCode, FillRegionInfo regionInfo) {
        if (regionInfo == null || regionCode == null) {
            return;
        }
        regionInfo.setRegionTreeName("北京市|市辖区|东城区");
    }
}
