package com.cgzd.domain.account.mapper.primary;

import com.cgzd.common.account.dto.SysStudentNameCardDto;
import com.cgzd.common.account.dto.SysStudentSearchDto;
import com.cgzd.common.account.vo.MessageStudentVo;
import com.cgzd.common.account.vo.SysStudentItemVo;
import com.cgzd.domain.account.entity.SysStudent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysStudentMapper {

    int insert(SysStudent record);

    int insertSelective(SysStudent record);

    SysStudent selectById(Long id);

    /**
     * 根据学员id更新学员信息
     * @param record 更新实体
     * @return 成功行数
     */
    int updateById(SysStudent record);

    int updateByPrimaryKey(SysStudent record);

    /**
     * 根据用户id查询学员信息
     * @param userId 用户id
     * @return 学员信息
     */
    SysStudent selectByUserId(Long userId);

    /**
     * 根据学员id统计学员数量
     * @param id 学员id
     * @return 学员数量
     */
    int count(Long id);

    /**
     * 查询买课学员列表
     * @param dto 查询参数
     * @return 学员列表
     */
    List<SysStudentItemVo> getActiveStudentList(SysStudentSearchDto dto);

    /**
     * 根据学员id列表查询学员列表
     * @param idList 学员id列表
     * @return 学员列表
     */
    List<SysStudentItemVo> getStudentsByIdList(List<Long> idList);

    /**
     * 根据学员id查询学员手机号
     *
     * @param id 学员id
     * @return 学员手机号
     */
    String getPhoneById(Long id);

    /**
     * 更新学员的真实名称和证件号码
     * @param sysStudentNameCardDto
     * @return
     */
    public int updateStudentNameOrCard(SysStudentNameCardDto sysStudentNameCardDto);

    /**
     *
     * @param phoneOrName
     * @param readFlag
     * @return
     */
    public List<MessageStudentVo> getStudentList(@Param("phoneOrName")String phoneOrName,
                                                 @Param("readFlag")Integer readFlag);

    /**
     * 发送通知-筛选学员列表
     *
     * @param idList 排除掉的学员ID集合
     * @return 学员信息集合
     */
    List<MessageStudentVo> getStudentListAll(@Param("list") List<Long> idList);
}
