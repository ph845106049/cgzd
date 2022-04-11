package com.cgzd.domain.account.mapper.primary;

import com.cgzd.domain.account.entity.AppPromotionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @Classname AppPromotionRecordMapper
 * @Author hongyu.guo
 * @Description
 * @Date 2022/4/8 16:53
 */
@Mapper
public interface AppPromotionRecordMapper {

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    AppPromotionRecord queryById(Long id);

    /**
     * 查询指定行数据
     *
     * @param appPromotionRecord 查询条件
     * @param pageable         分页对象
     * @return 对象列表
     */
    List<AppPromotionRecord> queryAllByLimit(AppPromotionRecord appPromotionRecord, @Param("pageable") Pageable pageable);

    /**
     * 统计总行数
     *
     * @param appPromotionRecord 查询条件
     * @return 总行数
     */
    long count(AppPromotionRecord appPromotionRecord);

    /**
     * 新增数据
     *
     * @param appPromotionRecord 实例对象
     * @return 影响行数
     */
    int insert(AppPromotionRecord appPromotionRecord);

    /**
     * 批量新增数据（MyBatis原生foreach方法）
     *
     * @param entities List<AppPromotionRecord> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<AppPromotionRecord> entities);

    /**
     * 批量新增或按主键更新数据（MyBatis原生foreach方法）
     *
     * @param entities List<AppPromotionRecord> 实例对象列表
     * @return 影响行数
     * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
     */
    int insertOrUpdateBatch(@Param("entities") List<AppPromotionRecord> entities);

    /**
     * 修改数据
     *
     * @param appPromotionRecord 实例对象
     * @return 影响行数
     */
    int update(AppPromotionRecord appPromotionRecord);


    /**
     * 通过appId和活动Id修改数据
     * @param record
     * @return
     */
    int updateByAppUserIdAndActivityId(AppPromotionRecord record);

    /**
     * 通过appId和活动Id查询数据
     * @param record
     * @return
     */
    int selectByAppUserIdAndActivityId(AppPromotionRecord record);
}
