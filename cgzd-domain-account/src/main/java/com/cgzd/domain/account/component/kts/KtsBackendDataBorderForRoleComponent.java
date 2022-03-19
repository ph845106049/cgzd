package com.cgzd.domain.account.component.kts;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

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
        private String officeTreePath;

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
        //todo: 依赖角色接口
        return DataBorderEnum.PATH_TREE;
    }

    private DataBorderEnum getDataBorderByUserId(Integer userId,Collection<String> roles) {
        //todo: 依赖角色接口
        return DataBorderEnum.PATH_TREE;
    }

    public DataBorderInfo getTreePathByUserRole(Integer userId) {
        DataBorderEnum dataBorderEnum = getDataBorderByUserId(userId);
        String officeTreePath = ktsOrgUserComponent.getOfficeTreePathByUserId(userId);
        DataBorderInfo dataBorderInfo = new DataBorderInfo(dataBorderEnum,officeTreePath);
        return dataBorderInfo;
    }

}
