package com.cgzd.common.account.dto.kts.backend.user.consultant;

import com.cgzd.common.account.dto.kts.backend.user.SearchBaseParam;
import lombok.Data;

import java.util.Collection;

/**
 * @author dlkang
 * @create 2022/3/2 18:06
 * @description
 */
@Data
public class ConsultantSearchParam extends SearchBaseParam {
    //账号禁用状态，0：账号被禁用，1：正常
    private Integer status;
    //姓名
    private String realName;
    //手机号
    private String phone;
    //机构id
    private Integer orgId;
    //private Collection<Integer> orgIdRange;
//    private String officeTreePath;

}