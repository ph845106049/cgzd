package com.cgzd.domain.account.service.kts;


import com.cgzd.common.account.dto.kts.backend.KtsUserMeditationRecordsDto;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsSumVo;
import com.cgzd.common.account.vo.kts.user.KtsUserMeditationRecordsVo;
import com.github.pagehelper.PageInfo;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
public interface KtsUserMeditationRecordsService {

    /**
    * 根据id查询信息
    * @param id id
    * @return KtsUserMeditationRecords
    */
    KtsUserMeditationRecordsVo getKtsUserMeditationRecordsById(Integer id);

    PageInfo<KtsUserMeditationRecordsItemVo> myRecords(KtsUserMeditationRecordsDto dto);

    void updateListenTime(Integer uuid, Integer listenTimeLong, Integer id);

    /**
     * 删除播放记录
     */
    void delete(Integer uuid, Integer id);

    KtsUserMeditationRecordsSumVo sum(Integer uuid);
}
