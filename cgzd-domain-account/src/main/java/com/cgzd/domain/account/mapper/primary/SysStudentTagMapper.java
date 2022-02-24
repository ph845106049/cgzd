package com.cgzd.domain.account.mapper.primary;

import com.cgzd.domain.account.entity.SysStudentTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysStudentTagMapper {

    int insert(SysStudentTag record);

    /**
     * 批量插入
     * @param list
     * @return 成功行数
     */
    int insertBatch(List<SysStudentTag> list);

    int insertSelective(SysStudentTag record);

    SysStudentTag selectById(Long id);

    /**
     * 根据id动态更新学员标签
     * @param record 参数
     * @return 成功行数
     */
    int updateByIdSelective(SysStudentTag record);

    int updateById(SysStudentTag record);

    /**
     * 根据学员id查询学员标签
     * @param studentId 员id
     * @return 学员标签列表
     */
    List<SysStudentTag> selectByStudentId(Long studentId);

    /**
     * 根据学员id和标签id查询学员标签
     * @param studentId 学员id
     * @param tagId 标签id
     * @return 行数
     */
    int countByStudentIdAndTagId(@Param("studentId") Long studentId, @Param("tagId") Long tagId);

    /**
     * 根据id查询学员标签数量
     * @param id 学员标签id
     * @return 数量
     */
    int count(Long id);

    /**
     * 批量删除学员标签
     * @param deleteIds 学员标签id列表
     * @return
     */
    int deleteByIdBatch(List<Long> deleteIds);
}
