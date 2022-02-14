package com.cgzd.common.account.dto.kts;

import com.cgzd.common.account.dto.paging.PageBaseParam;
import lombok.Data;

import java.util.Collection;

/**
 * @author wangnan
 * @create 2022/2/14
 */
@Data
public class UserDataBaseInfoSearchDto extends PageBaseParam {
    private Collection<Integer> uuids;
    private Collection<String> idCards;

}
