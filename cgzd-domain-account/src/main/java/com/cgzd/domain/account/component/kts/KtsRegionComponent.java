package com.cgzd.domain.account.component.kts;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.dictionary.vo.kts.KtsRegionsItemVo;
import com.cgzd.feign.kts.feign.KtsRegionsFeign;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/2/16
 */
@Slf4j
@Component
public class KtsRegionComponent {

    @Data
    public  static  class  KtsRegionsItemInfo{
        private Integer code;
        private String name;
        private String treePath;
        private String treeName;

    }
    @Resource
    private KtsRegionsFeign ktsRegionsFeign;
    public static interface FillRegionInfo {
        void setRegionTreeName(String regionTreeName);
    }

    private List<KtsRegionsItemVo> getByCodes(Collection<Integer> codes) {
        final String methodName = "根据id批量获得区域信息";
        if (CollectionUtils.isEmpty(codes)) {
            return new ArrayList<>();
        }
        int codesSize = Optional.ofNullable(codes).orElse(new ArrayList<>()).size();
        Set<Integer> codeSet = codes.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(codeSet)) {
            log.warn("[{}] [结束] [请求参数集合中没有有效信息] [codes:{}]", methodName, JSONUtil.toJsonStr(codes));
            return new ArrayList<>();
        }
        int requestCodeSize = codeSet.size();
        try {
            BaseResponse<List<KtsRegionsItemVo>> baseResponse = ktsRegionsFeign.getByCodes(Lists.newArrayList(codeSet));
            List<KtsRegionsItemVo> responseData = baseResponse.getData();
            int size = Optional.ofNullable(responseData).orElse(new ArrayList<>()).size();
            log.info("[{}] [完成] [返回数量:{}] [原请求参数数量:{}] [实际请求参数数量:{}] [原请求参数:{}] [实际请求参数:{}]", methodName, size, codesSize, requestCodeSize,
                    JSONUtil.toJsonStr(codes), JSONUtil.toJsonStr(codeSet));
            return responseData;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [codes:%s]", methodName, JSONUtil.toJsonStr(codes));
            log.error(errorMsg, e);
        }
        return new ArrayList<>();
    }

    private KtsRegionsItemVo getByCode(Integer code){
        List<KtsRegionsItemVo> list = getByCodes(Lists.newArrayList(code));
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public KtsRegionsItemInfo getRegionsInfoByCode(Integer code){
        KtsRegionsItemVo itemVo = getByCode(code);
        KtsRegionsItemInfo info = convertKtsRegionsItemInfo(itemVo);
        return info;
    }

    private  KtsRegionsItemInfo convertKtsRegionsItemInfo(KtsRegionsItemVo vo){
        if (Objects.isNull(vo)) {
            return null;
        }
        KtsRegionsItemInfo info = new KtsRegionsItemInfo();
        info.setCode(vo.getCode());
        info.setName(vo.getName());
        info.setTreePath(vo.getTreePath());
        info.setTreeName(vo.getTreeName());
        return info;
    }
    public void fillRegionName(Integer regionCode, FillRegionInfo regionInfo) {
        if (regionInfo == null || regionCode == null) {
            return;
        }
        KtsRegionsItemVo vo = getByCode(regionCode);
        if (vo != null) {
            String treeName = vo.getTreeName();
            regionInfo.setRegionTreeName(treeName);
        }
    }
}
