package com.cgzd.domain.account.component.kts;

import com.cgzd.common.account.enums.kts.KtsOrgUserTypeEnum;
import com.google.common.collect.Lists;
import com.ruoyi.system.api.enums.RoleEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 根据后台登录账号的角色判断数据边界
 *
 * @author wangnan
 * @create 2022/3/19
 */
@Component
public class KtsBackendDataBorderForRoleComponent {

    @Resource
    private KtsOrgUserComponent ktsOrgUserComponent;
    @Resource
    private KtsOrgComponent ktsOrgComponent;
    @Resource
    private KtsRoleComponent ktsRoleComponent;

    private final static Map<String, String> roleWithOrgAdminTypeMapping = new HashMap<>();

    static {
        roleWithOrgAdminTypeMapping.put("bureau","bureau");
        //roleWithOrgAdminTypeMapping.put("org","");
        roleWithOrgAdminTypeMapping.put("school","school");
    }
    @Getter
    @Setter(AccessLevel.PRIVATE)
    @AllArgsConstructor
    public static  class DataBorderInfo{
        private DataBorderEnum dataBorderEnum;
        private KtsOrgUserComponent.TreePathInfo treePathInfo;
        private   Collection<Integer> orgIdRange;
        private boolean valid;
    }
    @Getter
    @AllArgsConstructor
    public static enum DataBorderEnum {
        ALL(100, "所有"),
        NONE(0, "空"),
        SELF(1, "自己"),
        PATH_TREE(2, "自己所属机构以自己所属机构的子机构数据"),
        ;
        private Integer code;
        private String text;
    }

    public DataBorderEnum getDataBorderByUserId(Integer userId) {
        List<KtsRoleComponent.RoleInfoFeign> roleInfoFeigns = ktsRoleComponent.getRolesByUserId(userId);
        Collection<String> roleKeyList = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(roleInfoFeigns)) {
            roleKeyList = roleInfoFeigns.stream().map(KtsRoleComponent.RoleInfoFeign::getRoleKey).collect(Collectors.toSet());
        }
        return getDataBorderByUserId(userId,roleKeyList);
    }

    private DataBorderEnum getDataBorderByUserId(Integer userId,Collection<String> roleKeyList) {
        if (roleKeyList.contains( RoleEnum.ADMINISTRATOR.getCode() )) {
            return DataBorderEnum.ALL;
        }
        KtsOrgUserComponent.TreePathInfo pathInfo = ktsOrgUserComponent.getOfficeTreePathByUserId(userId);
        if (pathInfo == null) {
            return DataBorderEnum.NONE;
        }
        String type = pathInfo.getType();
        if ("org".equals(type) || "bureau".equals(type) || "school".equals(type)) {
            return DataBorderEnum.PATH_TREE;
        }
        return DataBorderEnum.NONE;
    }

    public DataBorderInfo getTreePathByUserRole(Integer userId) {
        DataBorderEnum dataBorderEnum = getDataBorderByUserId(userId);
        KtsOrgUserComponent.TreePathInfo treePathInfo = ktsOrgUserComponent.getOfficeTreePathByUserId(userId);
        if (treePathInfo == null) {
            Integer invalidOrgId=-1;
            String invalidTreePath = "-1";
            KtsOrgUserComponent.TreePathInfo emptyTreePathInfo = new KtsOrgUserComponent.TreePathInfo(null, invalidTreePath, invalidOrgId);
            ArrayList<Integer> invalidOrgIdRange = Lists.newArrayList(invalidOrgId);
            return new DataBorderInfo(dataBorderEnum, emptyTreePathInfo, invalidOrgIdRange,false);
        }
        String type = treePathInfo.getType();
        String treePath = treePathInfo.getTreePath();
        Collection<Integer> orgIdList=null;
        //教育局管理员，需要额外获得教所属育局下所有机构Id。咨询师归属这些机构
        /*
            if (KtsOrgUserTypeEnum.BUREAU.getName().equals(type)) {
                //获得教育局下的所有机构
                List<KtsOrgComponent.FeignOrgInfo> orgList = ktsOrgComponent.getOrgByOfficeTreePath(treePath);
                if (CollectionUtils.isNotEmpty(orgList)) {
                    orgIdList = orgList.stream().map(KtsOrgComponent.FeignOrgInfo::getId).collect(Collectors.toList());
                }
            }
        */
        // 机构管理员，直接赋值对应的机构id
//        else if (KtsOrgUserTypeEnum.ORG.getName().equals(type)) {
//
//        }

        DataBorderInfo dataBorderInfo = new DataBorderInfo(dataBorderEnum,treePathInfo,orgIdList,true);
        return dataBorderInfo;
    }

}
