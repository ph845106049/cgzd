package com.cgzd.domain.account.service;


import com.cgzd.common.account.dto.SysStudentTagBatchDto;
import com.cgzd.common.account.dto.SysStudentTagDto;
import com.cgzd.common.account.vo.SysStudentTagItemVo;

import java.util.List;

public interface SysStudentTagService {

    /**
     * 创建学员标签
     * @param dto 学员标签
     */
    void create(SysStudentTagDto dto);

    /**
     * 创建或更新学员标签列表
     * @param dto 学员标签列表
     * @return success or error
     */
    void createOrUpdate(SysStudentTagBatchDto dto);

    /**
     * 根据标签id删除学员标签
     * @param id 标签id
     */
    void deleteById(Long id);

    /**
     * 根据学员id查询学员标签列表
     * @param studentId 学员id
     * @return 学员标签列表
     */
    List<SysStudentTagItemVo> getStudentTagList(Long studentId);
}
