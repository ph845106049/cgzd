package com.cgzd.domain.account.service.kts;

import com.cgzd.common.account.dto.kts.KtsHitRecordsDto;
import com.cgzd.common.account.vo.kts.user.KtsHitRecordsVo;

/**
 * <p>
 * 用户点击记录 服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-18
 */
public interface KtsHitRecordsService {

    /**
    * 根据id查询用户点击记录信息
    * @param id 用户点击记录id
    * @return KtsHitRecords
    */
    KtsHitRecordsVo getKtsHitRecordsById(Integer id);

    /**
    * 创建用户点击记录
    * @param dto 创建dto
    */
    void createKtsHitRecords(KtsHitRecordsDto dto);

    /**
    * 更新用户点击记录
    * @param dto 封信dto
    */
    void updateKtsHitRecords(KtsHitRecordsDto dto);

    /**
    * 根据id删除用户点击记录
    * @param id 用户点击记录id
    */
    void deleteKtsHitRecordsById(Integer id);

}
