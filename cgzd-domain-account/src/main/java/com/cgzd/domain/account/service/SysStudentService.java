package com.cgzd.domain.account.service;

import com.cgzd.common.account.dto.PayAddStudentDto;
import com.cgzd.common.account.dto.SysStudentDto;
import com.cgzd.common.account.dto.SysStudentNameCardDto;
import com.cgzd.common.account.dto.SysStudentSearchDto;
import com.cgzd.common.account.vo.MessageStudentVo;
import com.cgzd.common.account.vo.SysCounselorInfoVo;
import com.cgzd.common.account.vo.SysStudentItemVo;
import com.cgzd.common.account.vo.SysStudentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface SysStudentService {

    /**
     * 根据用户id生成学员信息
     *
     * @param payAddStudentDto
     */
    SysStudentVo createStudent(PayAddStudentDto payAddStudentDto);

    /**
     * 更新学员信息
     *
     * @param dto 入参实体
     */
    void updateStudent(SysStudentDto dto);

    /**
     * 获取学员管理分页列表
     *
     * @param dto 查询参数
     * @return 学员分页列表
     */
    PageInfo<SysStudentItemVo> getStudentPageList(SysStudentSearchDto dto,Long userId);

    /**
     * 根据学员id查询学员信息
     *
     * @param id 学员id
     * @return 学员信息
     */
    SysStudentVo getStudentById(Long id);

    /**
     * 根据用户id查询学员信息
     *
     * @param userId 用户id
     * @return 学员信息
     */
    SysStudentVo getStudentByUserId(Long userId);

    /**
     * 校验学员是否存在
     *
     * @param id 学员id
     */
    void checkIdExists(String id);

    /**
     * 根据学员id列表查询学员列表
     *
     * @param idList 学员idList
     * @return 学员列表
     */
    List<SysStudentItemVo> getStudentsByIdList(List<Long> idList);

    /**
     * 根据学员id查询学员手机号
     *
     * @param id 学员id
     * @return 学员手机号
     */
    String getStudentPhone(Long id);

    /**
     *  修改学员真是名称和证件号码
     * @param dto
     * @return
     */
    public BaseResponse updateStudentNameAndCard(SysStudentNameCardDto dto);


    /**
     * 发送通知-筛选学员列表
     * @param phoneOrName 手机号或者姓名
     * @param readFlag   1：已读学员  0：历史学员
     * @return
     */
    public BaseResponse<PageInfo<MessageStudentVo >> getStudentList(Integer pageNo,Integer pageSize,String phoneOrName,List<String> readFlag);

    /**
     * 发送通知-筛选学员列表
     *
     * @param idList 排除掉的学员ID集合
     * @return 学员信息集合
     */
    BaseResponse<List<MessageStudentVo>> getStudentListAll(List<Long> idList);

    /**
     * 获取顾问信息
     * @param userId
     * @return
     */
    SysCounselorInfoVo getSysCounselorInfo(Long userId);
}
