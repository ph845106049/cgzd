package com.cgzd.domain.account.service.impl.kts;

import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.domain.account.service.kts.CommonMediaService;
import com.cgzd.resources.enums.MimeTypeEnum;
import com.cgzd.resources.feign.kts.KtsMediaFeign;
import com.cgzd.resources.pojo.vo.kts.KtsMediaItemVo;
import com.cgzd.resources.pojo.vo.kts.KtsMediaVo;
import com.cgzd.resources.pojo.vo.kts.KtsMimeTypeImgVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CommonMediaServiceImpl implements CommonMediaService {

    @Resource
    private KtsMediaFeign ktsMediaFeign;

    /**
     * 媒体小图标，初始化后缓存在内存中
     */
    private Map<String, String> mimeTypeImgMap = new HashMap<>();

    @Override
    public KtsMediaVo getSingleMedia(Long fileId) {
        return ResultUtil.feignResult(ktsMediaFeign::getKtsMediaById, fileId, "查询媒体文件");
    }

    /**
     * 批量获取文件信息
     */
    @Override
    public Map<Long, KtsMediaItemVo> getMediaMap(Collection<Long> fileIds) {
        if (CollectionUtils.isEmpty(fileIds)) {
            return Collections.emptyMap();
        }
        List<KtsMediaItemVo> medias = getMedias(fileIds);
        return medias.stream().collect(Collectors.toMap(KtsMediaItemVo::getId, s -> s));
    }

    @Override
    public List<KtsMediaItemVo> getMedias(Collection<Long> fileIds) {
        if (CollectionUtils.isEmpty(fileIds)) {
            return Collections.emptyList();
        }
        List<KtsMediaItemVo> medias = ResultUtil.feignResult(ktsMediaFeign::getKtsMediaByIds, new ArrayList<>(fileIds), "批量查询媒体文件");
        if (CollectionUtils.isEmpty(medias)) {
            return Collections.emptyList();
        }
        return medias;
    }


    @Override
    public String getMimeTypeImg(String mineType) {
        if (StringUtils.isEmpty(mineType)) {
            return mimeTypeImgMap.get(MimeTypeEnum.DEFAULT.getType());
        }
        initMimeTypeImgMap();
        String mimeTypeImg = mimeTypeImgMap.get(mineType);
        if (StringUtils.isEmpty(mimeTypeImg)) {
            log.info("媒体类型未识别，mimeType = {}, mimeTypeImgMap = {}", mineType, JSONObject.toJSONString(mimeTypeImgMap));
            return mimeTypeImgMap.get(MimeTypeEnum.DEFAULT.getType());
        }
        return mimeTypeImg;
    }

    /**
     * 同步方法，只初始化一次到内存中
     */
    private synchronized void initMimeTypeImgMap() {
        if (CollectionUtils.isEmpty(mimeTypeImgMap)) {
            List<KtsMimeTypeImgVo> mimeTypeImgs = getMimeTypeImgs();
            mimeTypeImgMap = mimeTypeImgs.stream().collect(
                    Collectors.toMap(KtsMimeTypeImgVo::getMimeType, KtsMimeTypeImgVo::getMimeTypeImg));
        }
    }

    private List<KtsMimeTypeImgVo> getMimeTypeImgs() {
        List<KtsMimeTypeImgVo> mimeTypeImgVos = ResultUtil.feignResult(ktsMediaFeign::getAllMimeTypeImgs, "获取所有文件对应的小图标");
        if (CollectionUtils.isEmpty(mimeTypeImgVos)) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未查询到媒体文件小图标映射");
        }
        return mimeTypeImgVos;
    }
}
