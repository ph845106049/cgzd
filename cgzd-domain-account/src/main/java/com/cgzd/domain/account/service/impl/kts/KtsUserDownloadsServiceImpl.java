package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsBatchDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsDto;
import com.cgzd.common.account.dto.kts.backend.KtsUserDownloadsSearchDto;
import com.cgzd.common.account.vo.kts.user.KtsDownloadBatchVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsFeignItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserDownloadsVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.domain.account.entity.kts.KtsUserDownloads;
import com.cgzd.domain.account.mapper.kts.KtsUserDownloadsMapper;
import com.cgzd.domain.account.service.kts.CommonMediaService;
import com.cgzd.domain.account.service.kts.KtsUserDownloadsService;
import com.cgzd.resources.pojo.vo.kts.KtsMediaItemVo;
import com.cgzd.resources.pojo.vo.kts.KtsMediaVo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户下载 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-12
 */
@Service
@Slf4j
public class KtsUserDownloadsServiceImpl implements KtsUserDownloadsService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsUserDownloadsMapper ktsUserDownloadsMapper;

    @Resource
    private CommonMediaService commonMediaService;

    @Override
    public KtsUserDownloadsVo getKtsUserDownloadsById(Integer id) {
        KtsUserDownloads ktsUserDownloads = ktsUserDownloadsMapper.selectById(id);
        return ktsUserDownloads == null ? null : convertToVo(ktsUserDownloads);
    }

    @Override
    public PageInfo<KtsUserDownloadsItemVo> index(KtsUserDownloadsSearchDto dto) {
        PageHelper.startPage(dto.getPageNum(), dto.getPageSize(), dto.getOrderBy());
        List<KtsUserDownloads> result = ktsUserDownloadsMapper.selectList(dto);
        if (CollectionUtils.isEmpty(result)) {
            return new PageInfo<>(Collections.emptyList());
        }
        // 批量获取媒体文件
        List<Long> fileIds = result.stream().map(s -> s.getMediaId().longValue()).distinct().collect(Collectors.toList());
        Map<Long, KtsMediaItemVo> mediaMap = commonMediaService.getMediaMap(fileIds);
        // 封装返回
        List<KtsUserDownloadsItemVo> list = result.stream().map(s -> {
            KtsUserDownloadsItemVo vo = new KtsUserDownloadsItemVo();
            BeanUtils.copyProperties(s, vo);
            // 设置小图标地址
            vo.setMimeTypeImg(commonMediaService.getMimeTypeImg(s.getMediaType()));
            // 如果附件存在，则设置未删除
            Optional.ofNullable(mediaMap.get(s.getMediaId().longValue())).ifPresent(m -> vo.setIsDel(Boolean.FALSE));
            return vo;
        }).collect(Collectors.toList());

        PageInfo<KtsUserDownloadsItemVo> page = new PageInfo<>(list);
        BeanUtils.copyProperties(result, page, "list");
        return page;
    }

    @Override
    public void store(KtsUserDownloadsDto dto) {
        // 已经记录过用户下载记录
        if (checkIfDownload(dto)) {
            return;
        }
        // 查询媒体文件信息
        KtsMediaVo media = commonMediaService.getSingleMedia(dto.getMediaId().longValue());
        if (media == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未查询到媒体文件");
        }
        // 封装实体
        KtsUserDownloads ktsUserDownloads = transferToInsertObj(dto, media);
        // 插入
        if (ktsUserDownloadsMapper.insertSelective(ktsUserDownloads) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"记录用户下载记录失败");
        }
    }

    @Override
    public Boolean checkIfDownload(KtsUserDownloadsDto dto) {
        if (dto.getUuid() == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "用户id不能为空");
        }
        // 查询是否收藏过
        KtsUserDownloads downloads = ktsUserDownloadsMapper.hasDownload(dto);
        return downloads == null ? Boolean.FALSE : Boolean.TRUE;
    }

    @Override
    public List<KtsUserDownloadsFeignItemVo> searchUserDownload(KtsUserDownloadsBatchDto dto) {
        List<KtsUserDownloads> result = ktsUserDownloadsMapper.hasDownloadBatch(dto);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result.stream().map(s -> {
            KtsUserDownloadsFeignItemVo vo = new KtsUserDownloadsFeignItemVo();
            BeanUtils.copyProperties(s, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void deleteKtsUserDownloadsById(Integer id, Integer uuid) {
        // 校验是否存在
        KtsUserDownloads downloads = ktsUserDownloadsMapper.selectById(id);
        if (downloads == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"未查询到下载记录");
        }
        if (!Objects.equals(downloads.getUuid(), uuid)) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"权限不足");
        }
        // 删除
        if (ktsUserDownloadsMapper.deleteById(id) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"删除下载记录失败");
        }
    }

    private KtsUserDownloadsVo convertToVo(KtsUserDownloads ktsUserDownloads) {
        KtsUserDownloadsVo vo = new KtsUserDownloadsVo();
        BeanUtils.copyProperties(ktsUserDownloads, vo);
        return vo;
    }

    private KtsUserDownloads transferToInsertObj(KtsUserDownloadsDto dto, KtsMediaVo media) {
        KtsUserDownloads downloads = new KtsUserDownloads();
        downloads.setUuid(dto.getUuid());
        downloads.setMediaId(dto.getMediaId());
        downloads.setTargetId(dto.getTargetId());
        downloads.setTargetType(dto.getTargetType());

        downloads.setMediaType(getMimeType(media.getFileName()));
        downloads.setMediaUrl(media.getKey());
        downloads.setMediaTitle(media.getOriginName());

        LocalDateTime now = LocalDateTime.now();
        downloads.setCreatedAt(now);
        downloads.setUpdatedAt(now);
        return downloads;
    }

    /**
     * 根据文件名获取文件类型
     * 例: xxx.pdf --> application/pdf
     */
    public static String getMimeType(String fileName) {
        if (!StringUtils.isEmpty(fileName)) {
            String[] split = fileName.split("\\.");
            if (split.length > 1) {
                return "application/" + split[1];
            }
        }
        return null;
    }


}
