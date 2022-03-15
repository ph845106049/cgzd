package com.cgzd.domain.account.component.kts;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.xinli.feign.XinLIRoleFeign;
import com.ruoyi.system.api.domain.ktsOrgsVo;
import com.ruoyi.system.api.vo.OrgsVo;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/3/14
 */
@Slf4j
@Component
public class KtsOrgComponent {
    @Resource
    private XinLIRoleFeign xinLIRoleFeign;
    @Data
    public static  class FeignOrgInfo{
        private Integer id;
        private  String name;
    }
    /**
     * 根据id获得机构名称
     * @param orgId
     * @return
     */
    public String getOrgName(Integer orgId){
        return format("mockOrgName-%s",orgId);
    }

    /**
     * 根据id批量获得机构信息
     * @param orgIds
     * @return
     */
    public Map<Integer,FeignOrgInfo> getOrgInfoMapByIds(Collection<Integer> orgIds) {
         final String methodName = "根据id批量获得机构信息";
        if (CollectionUtils.isEmpty(orgIds)) {
            return new HashMap<>();
        }

        OrgsVo orgsVo = new OrgsVo();
        orgsVo.setIds(new ArrayList<>(orgIds));
        try {
            BaseResponse<List<ktsOrgsVo>> listBaseResponse = xinLIRoleFeign.listByIds(orgsVo);
            List<ktsOrgsVo> data = listBaseResponse.getData();
            if (CollectionUtils.isEmpty(data)) {
                return new HashMap<>();
            }
            Map<Integer, FeignOrgInfo> map = new HashMap<>();
            data.forEach(item->{
                Integer orgId = item.getId();
                String name = item.getName();
                FeignOrgInfo feignOrgInfo = new FeignOrgInfo();
                feignOrgInfo.setId(orgId);
                feignOrgInfo.setName(name);
                map.put(orgId,feignOrgInfo);
            });
            return map;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [orgIds:%s]", methodName, JSONUtil.toJsonStr(orgIds));
            log.error(errorMsg, e);
        }
        return new HashMap<>();
    }

}
