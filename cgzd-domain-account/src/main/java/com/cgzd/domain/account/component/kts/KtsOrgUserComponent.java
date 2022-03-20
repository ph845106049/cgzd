package com.cgzd.domain.account.component.kts;

import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.account.enums.kts.KtsOrgUserTypeEnum;
import com.cgzd.domain.account.entity.kts.org.KtsOrgUsers;
import com.cgzd.domain.account.mapper.kts.KtsUserCardsMapper;
import com.cgzd.domain.account.mapper.kts.org.KtsOrgUsersMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author wangnan
 * @create 2022/3/19
 */
@Slf4j
@Component
public class KtsOrgUserComponent {

    @Resource
    private KtsOrgUsersMapper ktsOrgUsersMapper;
    @Resource
    private KtsOrgComponent ktsOrgComponent;
    @Resource
    private KtsOfficeComponent ktsOfficeComponent;

    private  static Set<String> officeUserTypeSet = new HashSet<>();
    private  static Set<String> orgUserTypeSet = new HashSet<>();

    static {
        officeUserTypeSet.add(KtsOrgUserTypeEnum.BUREAU.getName());
        officeUserTypeSet.add(KtsOrgUserTypeEnum.SCHOOL.getName());
        orgUserTypeSet.add(KtsOrgUserTypeEnum.ORG.getName());

    }
    @AllArgsConstructor(access = AccessLevel.PACKAGE)
    @Getter
    public  static  class  TreePathInfo{
            private  String type;
            private String treePath;
            private Integer orgId;
    }
    /**
     * @param userId
     * @return
     */
    public TreePathInfo getOfficeTreePathByUserId(Integer userId) {
        Example example = new Example(KtsOrgUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("userId", userId);
//        criteria.andEqualTo("type", userType);
        Page<KtsOrgUsers> page = PageHelper.startPage(1, 1);
        List<KtsOrgUsers> ktsOrgUsers = ktsOrgUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsOrgUsers)) {
            return null;
        }
        KtsOrgUsers daUsers = ktsOrgUsers.get(0);
        Integer typeId = daUsers.getTypeId();
        String type = daUsers.getType();

        // 教育局、学校
        if(officeUserTypeSet.contains(type)){
            String officeTreePath = getOfficeTreePath(typeId);
            TreePathInfo treePathInfoOfOffice = new TreePathInfo(type,officeTreePath,null);
            return treePathInfoOfOffice;
        }
        //机构
        if (orgUserTypeSet.contains(type)) {
            KtsOrgComponent.FeignOrgInfo orgInfo = ktsOrgComponent.getOrgInfoMapById(typeId);
            if (Objects.isNull(orgInfo)) {
                return null;
            }
            String officeTreePath = orgInfo.getOfficeTreePath();
            Integer orgId = orgInfo.getId();
            TreePathInfo orgTreePathInfo = new TreePathInfo(type,officeTreePath,orgId);
            return orgTreePathInfo;
        }
        return null;
    }

    private String  getOfficeTreePath(Integer id){
        OfficeInfoDto orgInfo = ktsOfficeComponent.getOfficeInfoById(id);
        if(Objects.isNull(orgInfo)){
            return null;
        }
        String officeTreePath = orgInfo.getTreePath();
        return officeTreePath;
    }
}
