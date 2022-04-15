package com.cgzd.domain.account.util;

import com.cgzd.common.market.pojo.entity.IEntityId;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.entity.IEntityCreateUpdateDate;
import com.cgzd.domain.account.entity.IEntityDelDateInfo;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Date;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
/**
 * @author wangnan
 * @create 2021/12/3
 */
public class EntityUtil {
    public static void setSnowflakeEntityId(IEntityId entityId, Long dataCenterId) {
        entityId.setId(SnowflakeUtil.init(dataCenterId));
    }
    public static void setSnowflakeEntityId(IEntityId entityId) {
        setSnowflakeEntityId(entityId, 0L);
    }
    public static Long getSnowflakeId() {
        return SnowflakeUtil.init(0L);
    }

    public static void setEntityUpdateDate(IEntityCreateUpdateDate entityUpdateInfo){
        entityUpdateInfo.setUpdateTime(new Date());
    }

    public static void setEntityCreateDate(IEntityCreateUpdateDate entityUpdateInfo){
        entityUpdateInfo.setCreateTime(new Date());
    }

    public static void setEntityCreateUpdateDate(IEntityCreateUpdateDate entityUpdateInfo){
        Date createUpdate = new Date();
        entityUpdateInfo.setCreateTime(createUpdate);
        entityUpdateInfo.setUpdateTime(createUpdate);
    }
    public static void setEntityDelDate(IEntityDelDateInfo entityDelDate){
        entityDelDate.setDelTime(new Date());
    }
}
