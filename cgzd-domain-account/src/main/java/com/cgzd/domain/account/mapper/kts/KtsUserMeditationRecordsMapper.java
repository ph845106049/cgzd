package com.cgzd.domain.account.mapper.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserMeditationRecordsDto;
import com.cgzd.domain.account.entity.kts.KtsUserMeditationRecords;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-16
 */
@Mapper
public interface KtsUserMeditationRecordsMapper {

    /**
     * 插入
     * @param record 实体
     * @return 成功行数
     */
    int insert(KtsUserMeditationRecords record);

    /**
     * 动态插入
     * @param record 实体
     * @return 成功行数
     */
    int insertSelective(KtsUserMeditationRecords record);

    /**
     * 根据id更新
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(KtsUserMeditationRecords record);

    /**
     * 统计用户播放数量
     */
    int count(@Param("uuid") Integer uuid, @Param("targetType") String targetType);

    /**
     * 根据id查询
     * @param id id
     * @return 信息
     */
    KtsUserMeditationRecords selectById(Integer id);


    List<KtsUserMeditationRecords> selectList(KtsUserMeditationRecordsDto dto);

    KtsUserMeditationRecords selectByUserIdAndTargetId(@Param("userId") Integer userId,
                                                       @Param("targetId") Integer targetId, @Param("targetType") String targetType);

    int deleteById(Integer id);

    Integer sumListenTime(@Param("uuid") Integer uuid, @Param("targetType") String targetType);
}
