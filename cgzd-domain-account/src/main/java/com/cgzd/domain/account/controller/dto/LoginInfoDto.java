package com.cgzd.domain.account.controller.dto;

import com.cgzd.domain.account.component.kts.KtsBackendDataBorderForRoleComponent;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;

/**
 * @author wangnan
 * @create 2022/3/19
 */

@Setter(AccessLevel.PRIVATE)
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LoginInfoDto {
    private  Integer userId;
    private  String userName;
    private  Integer userDataUuid;
    private  String officeTreePath;
    private Collection<Integer> orgRange;
    private KtsBackendDataBorderForRoleComponent.DataBorderEnum dataBorderEnum;
    private boolean valid;
}
