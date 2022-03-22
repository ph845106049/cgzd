package com.cgzd.domain.account.component.kts;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsOffice;
import com.cgzd.domain.account.mapper.kts.KtsOfficeMapper;
import com.cgzd.feign.kts.feign.KtsRegionsFeign;
import com.cgzd.xinli.feign.XinLIRoleFeign;
import com.google.common.collect.Lists;
import com.ruoyi.system.api.domain.KtsOfficeDeptsVo;
import com.ruoyi.system.api.vo.ktsOfficeSearchVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/2/11
 */
@Slf4j
@Component
public class KtsOfficeComponent {


    @Resource
    private KtsOfficeMapper ktsOfficeMapper;

    public static  interface FillOfficeInfo{
        void setOfficeTreePath(String officeTreePath);
    }

    private List<OfficeInfoDto> getListByIds(Collection<Integer> officeIds){
        Example example = new Example(KtsOffice.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("id",officeIds);
        List<KtsOffice> ktsOffices = ktsOfficeMapper.selectByExample(example);
        if(CollectionUtil.isEmpty(ktsOffices)){
            return new ArrayList<>();
        }
        List<OfficeInfoDto> infoDtos = new ArrayList<>();
        ktsOffices.forEach(data->{
            OfficeInfoDto dto = convertOfficeInfoDto(data);
            infoDtos.add(dto);
        });
        return infoDtos;
    }
    public OfficeInfoDto getOfficeInfoById(Integer  officeId){
        List<OfficeInfoDto> infoDtos = getOfficeInfoByIds(Lists.newArrayList(officeId));
        if (CollectionUtils.isEmpty(infoDtos)) {
            return null;
        }
        return infoDtos.get(0);
    }
    public List<OfficeInfoDto> getOfficeInfoByIds(Collection<Integer> officeIds) {
         final String methodName = "根据OfficeId批量获得Office信息";
        if (CollectionUtil.isEmpty(officeIds)) {
               log.warn("[{}] [结束] [参数为空] [officeIds:{}]", methodName, JSONUtil.toJsonStr(officeIds));
            return new ArrayList<>();
        }
        int officeIdsSize = officeIds.size();
        List<Integer> paramIds = officeIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(paramIds)) {
            log.warn("[{}] [结束] [参数为空] [officeIdsSize:{}] [paramIdsSize:{}] [paramIds:{}]",
                    methodName, officeIdsSize, paramIds,JSONUtil.toJsonStr(officeIds),JSONUtil.toJsonStr(paramIds));
            return new ArrayList<>();
        }
        try {
            log.info("[{}] [请求接口参数] [paramIds:{}]", methodName,JSONUtil.toJsonStr(paramIds));
            List<OfficeInfoDto> infoDtos = getListByIds(paramIds);
               log.info("[{}] [完成] [返回结果:{}] [paramIds:{}]", methodName,JSONUtil.toJsonStr(infoDtos),JSONUtil.toJsonStr(paramIds));
            return infoDtos;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [paramIds:%s]", methodName,JSONUtil.toJsonStr(paramIds));
            log.error(errorMsg, e);
        }
        return new ArrayList<>();

    }

    private OfficeInfoDto convertOfficeInfoDto(KtsOffice ktsOffice){
        OfficeInfoDto officeInfoDto = new OfficeInfoDto();
        officeInfoDto.setOfficeId(ktsOffice.getId());
        officeInfoDto.setName(ktsOffice.getName());
        officeInfoDto.setTreePath(ktsOffice.getTreePath());
        return officeInfoDto;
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
