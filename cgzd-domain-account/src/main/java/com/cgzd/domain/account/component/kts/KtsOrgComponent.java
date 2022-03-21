package com.cgzd.domain.account.component.kts;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.org.KtsOrgUsers;
import com.cgzd.domain.account.entity.kts.org.KtsOrgs;
import com.cgzd.domain.account.mapper.kts.org.KtsOrgsMapper;
import com.cgzd.xinli.feign.XinLIRoleFeign;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.ruoyi.system.api.domain.ktsOrgsVo;
import com.ruoyi.system.api.vo.OrgsVo;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    @Resource
    private KtsOrgsMapper ktsOrgsMapper;
    @Data
    public static  class FeignOrgInfo{
        private Integer id;
        private  String name;
        private Integer officeId;
        private String officeTreePath;
    }
    /**
     * 根据id获得机构名称
     * @param orgId
     * @return
     */
    public String getOrgName(Integer orgId) {
        List<FeignOrgInfo> orgList = getOrgByIds(Lists.newArrayList(orgId));
        if (CollectionUtils.isEmpty(orgList)) {
            return "";
        }
        FeignOrgInfo feignOrgInfo = orgList.get(0);
        String name = feignOrgInfo.getName();
        return name;
    }

    public List<FeignOrgInfo> getOrgByOfficeTreePath(String officeTreePath) {
        Example example = new Example(KtsOrgs.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andLike("officeTreePath", officeTreePath.concat("%"));
        List<KtsOrgs> orgList = ktsOrgsMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(orgList)) {
            return new ArrayList<>();
        }
        return orgList.stream().map(this::convertKtsOrgsVo).collect(Collectors.toList());
    }
    private List<FeignOrgInfo> getOrgByIds(Collection<Integer> orgIds) {
         final String methodName = "根据组织id批量获得组织信息";
        Example example = new Example(KtsOrgs.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("id", orgIds);
       // List<KtsOrgs> orgList = ktsOrgsMapper.selectByExample(example);
        OrgsVo orgsVo = new OrgsVo();
        orgsVo.setIds(Lists.newArrayList(orgIds));
        try {
               log.info("[{}] [请求参数] [orgsVo:{}]", methodName,JSONUtil.toJsonStr(orgsVo));
            BaseResponse<List<ktsOrgsVo>> baseResponse  = xinLIRoleFeign.listByIds(orgsVo);
            List<ktsOrgsVo> orgList = baseResponse.getData();
            log.info("[{}] [返回结果] [baseResponse：{}] [orgsVo:{}]", methodName, JSONUtil.toJsonStr(baseResponse), JSONUtil.toJsonStr(orgsVo));
            if (CollectionUtils.isEmpty(orgList)) {
                   log.warn("[{}] [结束] [返回结果为空] [orgsVo:{}]", methodName,JSONUtil.toJsonStr(orgsVo));
                return new ArrayList<>();
            }
            List<FeignOrgInfo> resultList = orgList.stream().map(this::convertKtsOrgsVo).collect(Collectors.toList());
               log.info("[{}] [完成] [resultList:{}] [orgsVo:{}]", methodName,JSONUtil.toJsonStr(resultList),JSONUtil.toJsonStr(orgsVo));
            return resultList;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [orgsVo:%s]", methodName,JSONUtil.toJsonStr(orgsVo));
            log.error(errorMsg, e);
        }

        return new ArrayList<>();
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
        try {
            List<FeignOrgInfo> orgList = getOrgByIds(orgIds);
            if (CollectionUtils.isEmpty(orgList)) {
                return new HashMap<>();
            }
            Map<Integer, FeignOrgInfo> map = orgList.stream().collect(Collectors.toMap(FeignOrgInfo::getId, Function.identity(),(o,n)->n));
            return map;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [orgIds:%s]", methodName, JSONUtil.toJsonStr(orgIds));
            log.error(errorMsg, e);
        }
        return new HashMap<>();
    }

    public FeignOrgInfo getOrgInfoMapById(Integer orgId) {
        Map<Integer, FeignOrgInfo> infoMap = getOrgInfoMapByIds(Lists.newArrayList(orgId));
        FeignOrgInfo feignOrgInfo = infoMap.get(orgId);
        return feignOrgInfo;
    }
    private FeignOrgInfo convertKtsOrgsVo(ktsOrgsVo ktsOrgsVo){
        FeignOrgInfo feignOrgInfo = new FeignOrgInfo();
        feignOrgInfo.setId(ktsOrgsVo.getId());
        feignOrgInfo.setName(ktsOrgsVo.getName());
        feignOrgInfo.setOfficeId(ktsOrgsVo.getOfficeId());
        feignOrgInfo.setOfficeTreePath(ktsOrgsVo.getOfficeTreePath());
        return feignOrgInfo;
    }
    private FeignOrgInfo convertKtsOrgsVo(KtsOrgs ktsOrgs){
        FeignOrgInfo feignOrgInfo = new FeignOrgInfo();
        feignOrgInfo.setId(ktsOrgs.getId());
        feignOrgInfo.setName(ktsOrgs.getName());
        feignOrgInfo.setOfficeId(ktsOrgs.getOfficeId());
        feignOrgInfo.setOfficeTreePath(ktsOrgs.getOfficeTreePath());
        return feignOrgInfo;
    }

}
