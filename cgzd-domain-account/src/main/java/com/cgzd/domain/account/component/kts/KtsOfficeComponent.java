package com.cgzd.domain.account.component.kts;

import cn.hutool.core.collection.CollectionUtil;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/2/11
 */
@Slf4j
@Component
public class KtsOfficeComponent {
    public static  interface FillOfficeInfo{
        void setOfficeTreePath(String officeTreePath);
    }
    public List<OfficeInfoDto> getOfficeInfoByIds(Collection<Integer> officeIds) {
        if (CollectionUtil.isEmpty(officeIds)) {
            return new ArrayList<>();
        }
        List<Integer> ids = officeIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //todo: 模拟数据
        List<OfficeInfoDto> infoDtos = new ArrayList<>();
        ids.forEach(id->{
            OfficeInfoDto officeInfoDto = new OfficeInfoDto();
            officeInfoDto.setOfficeId(id);
            officeInfoDto.setName(String.format("office-mock-%s",id));
            infoDtos.add(officeInfoDto);
        });
        return infoDtos;
    }
    public  Map<Integer, OfficeInfoDto>getOfficeInfoMapByIds(Collection<Integer> officeIds) {
        List<OfficeInfoDto> officeInfoByIds = getOfficeInfoByIds(officeIds);
        Map<Integer, OfficeInfoDto> map = officeInfoByIds.stream().collect(Collectors.toMap(OfficeInfoDto::getOfficeId, Function.identity(), (o, n) -> o));
        return map;
    }

    public void fillRegionName(Integer officeId, FillOfficeInfo fillOfficeInfo) {
        if (fillOfficeInfo == null || officeId==null) {
            return;
        }
        fillOfficeInfo.setOfficeTreePath(",27,41,");
    }
}
