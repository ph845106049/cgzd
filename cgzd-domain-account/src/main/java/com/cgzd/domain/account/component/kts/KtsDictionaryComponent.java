package com.cgzd.domain.account.component.kts;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.dictionary.vo.kts.KtsDictsItemVo;
import com.cgzd.feign.kts.feign.KtsDictsFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/3/14
 */
@Slf4j
@Component
public class KtsDictionaryComponent {
    @Resource
    private KtsDictsFeign ktsDictsFeign;

    public List<String> getNameListByCodes(Collection<String> codes) {
         final String methodName = "根据codes获得字典名称";
        List<KtsDictsItemVo> ktsDictsItemListByCodes = getKtsDictsItemListByCodes(codes);
        if (CollectionUtils.isEmpty(ktsDictsItemListByCodes)) {
               log.warn("[{}] [结束] [结果为空 [codes:{}]", methodName,JSONUtil.toJsonStr(codes));
            return new ArrayList<>();
        }
        List<String> nameList = ktsDictsItemListByCodes.stream().map(KtsDictsItemVo::getName).collect(Collectors.toList());
           log.info("[{}] [完成] [nameList:{}] [codes:{}]", methodName,JSONUtil.toJsonStr(nameList),JSONUtil.toJsonStr(codes));
        return nameList;
    }

    public List<Integer> getIdListByCodes(Collection<String> codes) {
        final String methodName = "根据codes获得字典id";
        List<KtsDictsItemVo> ktsDictsItemListByCodes = getKtsDictsItemListByCodes(codes);
        if (CollectionUtils.isEmpty(ktsDictsItemListByCodes)) {
            log.warn("[{}] [结束] [结果为空 [codes:{}]", methodName,JSONUtil.toJsonStr(codes));
            return new ArrayList<>();
        }
        List<Integer> idList = ktsDictsItemListByCodes.stream().map(KtsDictsItemVo::getId).collect(Collectors.toList());
        log.info("[{}] [完成] [nameList:{}] [codes:{}]", methodName,JSONUtil.toJsonStr(idList),JSONUtil.toJsonStr(codes));
        return idList;
    }

    public List<KtsDictsItemVo> getKtsDictsItemListByCodes(Collection<String> codes) {
        final String methodName = "根据codes批量获得group为tag的字典列表";
        if (CollectionUtils.isEmpty(codes)) {
            log.warn("[{}] [结束] [参数为空]", methodName);
            return new ArrayList<>();
        }
        try {
            log.info("[{}] [请求参数] [codes:{}]", methodName, JSONUtil.toJsonStr(codes));
            BaseResponse<List<KtsDictsItemVo>> res = ktsDictsFeign.getDictsByGroup("tag", null);
            log.info("[{}] [完成] [返回结果:{}] [codes:{}]", methodName, JSONUtil.toJsonStr(res), JSONUtil.toJsonStr(codes));
            List<KtsDictsItemVo> data = res.getData();
            if (CollectionUtils.isEmpty(data)) {
                return new ArrayList<>();
            }
            Set<String> codeSet = codes.stream().collect(Collectors.toSet());
            List<KtsDictsItemVo>  voList = new ArrayList<>(codes.size());
            for (KtsDictsItemVo datum : data) {
                String code = datum.getCode();
                if (codeSet.contains(code)) {
                    voList.add(datum);
                }
            }
            return voList;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [codes:%s]", methodName, JSONUtil.toJsonStr(codes));
            log.error(errorMsg, e);
        }
        return new ArrayList<>();
    }
}
