package com.cgzd.domain.account.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.SysStudentTagBatchDto;
import com.cgzd.common.account.dto.SysStudentTagDto;
import com.cgzd.common.account.vo.SysStudentTagItemVo;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.dictionary.vo.tag.TagListVO;
import com.cgzd.domain.account.mapper.SysStudentTagMapper;
import com.cgzd.domain.account.entity.SysStudentTag;
import com.cgzd.domain.account.service.SysStudentService;
import com.cgzd.domain.account.service.SysStudentTagService;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.feign.tag.feign.TagFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SysStudentTagServiceImpl implements SysStudentTagService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private SysStudentTagMapper sysStudentTagMapper;

    @Resource
    private SysStudentService sysStudentService;

    @Resource
    private TagFeign tagFeign;
    @Resource
    private UniqueService uniqueService;
    @Override
    public void create(SysStudentTagDto dto) {
        // 校验学员是否存在
        sysStudentService.checkIdExists(String.valueOf(dto.getStudentId()));
        // 校验标签是否存在
        checkStudentTagExists(dto);
        // 封装
        SysStudentTag tag = convertToInsertObj(dto);
        // 插入
        if (sysStudentTagMapper.insert(tag) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeConsEnum.SCHOOL_STUDENT_TAG_INSERT_ERROR);
        }
    }

    /**
     * 创建或更新学员标签列表(如果数据库存在，忽略；如果数据库不存在，新增；如果数据库多余，删除；)
     *
     * @param dto 学员标签列表
     */
    @Override
    @Transactional
    public void createOrUpdate(SysStudentTagBatchDto dto) {

        Long studentId = dto.getStudentId();
        // 校验学员是否存在
        sysStudentService.checkIdExists(String.valueOf(studentId));
        // 查询已有标签
        List<SysStudentTag> existTags = sysStudentTagMapper.selectByStudentId(studentId);
        if (CollectionUtils.isEmpty(existTags)) {
            existTags = Collections.emptyList();
        }
        List<Long> inTagIds = dto.getTagIds();
        List<Long> existTagIds = existTags.stream().map(SysStudentTag::getTagId).collect(Collectors.toList());
        // 新增未存在的标签
        if (!CollectionUtils.isEmpty(inTagIds)) {
            List<SysStudentTag> insertTags = inTagIds.stream().filter(id -> CollectionUtils.isEmpty(existTagIds) || !existTagIds.contains(id))
                    .map(id -> SysStudentTagDto.builder().studentId(studentId).tagId(id).build())
                    .map(this::convertToInsertObj)
                    .collect(Collectors.toList());
            if (!insertTags.isEmpty()) {
                if (sysStudentTagMapper.insertBatch(insertTags) <= ROWS_ZERO) {
                    throw new CgzdBaseException(CodeConsEnum.SCHOOL_STUDENT_TAG_INSERT_ERROR);
                }
            }
        }
        // 删除多余标签
        List<Long> deleteIds = existTags.stream().filter(tag -> CollectionUtils.isEmpty(inTagIds) || !inTagIds.contains(tag.getTagId()))
                .map(SysStudentTag::getId).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            if (sysStudentTagMapper.deleteByIdBatch(deleteIds) <= ROWS_ZERO) {
                throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_TAG_DELETE_ERROR);
            }
        }
    }

    @Override
    public void deleteById(Long id) {
        // 校验学员标签是否存在
        checkIdExists(id);
        // 封装实体
        SysStudentTag tag = SysStudentTag.builder().id(id).isDel(Boolean.TRUE).build();
        // 逻辑删除 ---> 失败 抛出异常
        if (sysStudentTagMapper.updateByIdSelective(tag) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_TAG_DELETE_ERROR);
        }
    }

    @Override
    public List<SysStudentTagItemVo> getStudentTagList(Long studentId) {
        // 查询学员标签列表
        List<SysStudentTag> tags = sysStudentTagMapper.selectByStudentId(studentId);
        if (CollectionUtils.isEmpty(tags)) {
            return Collections.emptyList();
        }
        // 封装vo，并查询标签名称
        return convertToVo(tags);
    }

    private void checkStudentTagExists(SysStudentTagDto dto) {
        int count = sysStudentTagMapper.countByStudentIdAndTagId(dto.getStudentId(), dto.getTagId());
        if (count > 0) {
            log.warn("repeat student tag, student_id = {}, tag_id = {}", dto.getStudentId(), dto.getTagId());
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_TAG_REPEAT_ERROR);
        }
    }

    private SysStudentTag convertToInsertObj(SysStudentTagDto dto) {
        LocalDateTime now = LocalDateTime.now();
        return SysStudentTag.builder().id(uniqueService.getSnowKey())
                .studentId(dto.getStudentId())
                .tagId(dto.getTagId())
                .createUser(RequestInfoUtil.getUserIdOrDefault())
                .createTime(now)
                .updateUser(RequestInfoUtil.getUserIdOrDefault())
                .updateTime(now)
                .isDel(Boolean.FALSE)
                .build();
    }

    private void checkIdExists(Long id) {
        if (sysStudentTagMapper.count(id) <= ROWS_ZERO) {
            log.warn("unidentified student tag id, id = {}", id);
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_TAG_UNIDENTIFIED_ID);
        }
    }


    private List<SysStudentTagItemVo> convertToVo(List<SysStudentTag> tags) {
        // 获取标签id列表
        List<Long> tagIds = tags.stream().map(SysStudentTag::getTagId).collect(Collectors.toList());
        // 根据标签id查询标签信息
        BaseResponse<List<TagListVO>> result = tagFeign.tagInfos(tagIds);
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            log.warn("can not find tag info by tag_id list, tagIds = {}", JSONObject.toJSONString(tags));
            throw new CgzdBaseException(CodeConsEnum.ACCOUNT_STUDENT_SEARCH_TAG_INFO_ERROR);
        }
        List<TagListVO> tagList = result.getData();
        List<Long> resultTagIds = tagList.stream().map(tag -> Long.valueOf(tag.getId())).collect(Collectors.toList());
        // 封装vo
        return tags.stream()
                .filter(tag -> resultTagIds.contains(tag.getTagId())) //过滤已经被删除的标签
                .map((tag) -> {
                    String tagId = String.valueOf(tag.getTagId());
                    SysStudentTagItemVo.SysStudentTagItemVoBuilder builder = SysStudentTagItemVo.builder()
                            .id(String.valueOf(tag.getId()))
                            .studentId(String.valueOf(tag.getStudentId()))
                            .tagId(tagId)
                            .tagName(tagList.stream().filter(t -> tagId.equals(t.getId())).map(TagListVO::getName).findFirst().orElse(StringUtils.EMPTY));
                    return builder.build();
                }).collect(Collectors.toList());
    }
}
