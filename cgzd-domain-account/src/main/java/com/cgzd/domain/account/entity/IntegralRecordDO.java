package com.cgzd.domain.account.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.cgzd.common.account.vo.IntegralRecordVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.cglib.beans.BeanCopier;

import java.io.Serializable;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/**
 * @author : fht
 * @date : 2021/11/16 11:07
 * @description : 积分记录 - DO
 */
@Data
public class IntegralRecordDO implements Serializable {

    private static final long serialVersionUID = -824213223234130953L;

    /**
     * ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long appUserId;

    /**
     * 学员ID
     */
    private Long studentId;

    /**
     * 事件类型 - 1:购买课程 2:课程学习
     */
    private Integer event;

    /**
     * 数量
     */
    private Integer amount;

    /**
     * 余额
     */
    private Integer balance;

    /**
     * 是否删除 0:正常 1:删除 默认0
     */
    private Integer isDel;

    /**
     * 创建人 - ID
     */
    private Long createUser;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改人 - ID
     */
    private Long updateUser;

    /**
     * 修改时间
     */
    private Date updateTime;


    /**
     * 模版ID
     */
    private static final String TEMPLATE_ID = "id";

    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    public IntegralRecordVO getVO() {
        IntegralRecordVO vo = new IntegralRecordVO();
        BeanCopier copier = BeanCopier.create(IntegralRecordDO.class, IntegralRecordVO.class, true);
        copier.copy(this, vo, (value, target, context) -> {
            if (Objects.nonNull(value) && context.toString().toLowerCase(Locale.ROOT).contains(TEMPLATE_ID)) {
                return value.toString();
            }
            return value;
        });
        return vo;
    }

}
