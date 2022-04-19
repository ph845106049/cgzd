package com.cgzd.domain.account.service.kts;

import com.cgzd.resources.pojo.vo.kts.KtsMediaItemVo;
import com.cgzd.resources.pojo.vo.kts.KtsMediaVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CommonMediaService {

    KtsMediaVo getSingleMedia(Long fileId);

    /**
     * 批量获取文件信息
     */
    Map<Long, KtsMediaItemVo> getMediaMap(Collection<Long> fileIds);

    List<KtsMediaItemVo> getMedias(Collection<Long> fileIds);

    /**
     * 根据媒体类型获取媒体文件小图标
     * @param mimeType 媒体类型 例：application/pdf
     * @return 文件小图标地址
     */
    String getMimeTypeImg(String mimeType);
}
