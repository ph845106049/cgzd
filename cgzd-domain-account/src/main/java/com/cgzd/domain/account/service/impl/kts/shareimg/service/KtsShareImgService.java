package com.cgzd.domain.account.service.impl.kts.shareimg.service;

import cn.hutool.core.date.ChineseDate;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.Week;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSONObject;
import com.cgzd.common.account.dto.kts.h5.KtsUserClocksDto;
import com.cgzd.common.account.enums.kts.TargetTypeEnum;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.domain.account.service.impl.kts.shareimg.entity.ShareImgContent;
import com.cgzd.domain.account.service.impl.kts.shareimg.factroy.KtsShareImgFactory;
import com.cgzd.file.feign.FileFeign;
import com.cgzd.knowledge.KtsArticlesFeign;
import com.cgzd.knowledge.vo.kts.KtsArticlesH5FeignVo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.imageio.stream.ImageOutputStream;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * 打卡分享图片生成
 */
@Service
@Slf4j
public class KtsShareImgService {

    @Resource
    private FileFeign fileFeign;
    @Resource
    private KtsArticlesFeign ktsArticlesFeign;

    /**
     * 生成分享图片并返回图片url
     *
     * @param dto 参数
     * @return 分享图片的url
     */
    public String generateAndUpload(KtsUserClocksDto dto) {
        if (!dto.getTargetType().equals(TargetTypeEnum.ARTICLE.getCode())) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的对象类型");
        }
        // 获取文章
        List<KtsArticlesH5FeignVo> articles = getArticles(Collections.singletonList(dto.getTargetId()));
        if (articles.size() <= 0 || Boolean.TRUE.equals(articles.get(0).getIsDel())) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "该文章已下架");
        }
        KtsArticlesH5FeignVo article = articles.get(0);
        // 构建上下文
        ShareImgContent content = new ShareImgContent();
        content.setUuid(dto.getUuid());
        // 设置文章标题
        content.setTitle(article.getTitle());
        LocalDate now = LocalDate.now();
        Date date = com.cgzd.common.util.DateUtil.toDate(now);
        // 设置月
        int month = now.getMonth().getValue();
        String monthStr = month >= 10 ? "" + month : "0" + month;
        content.setMonth(monthStr);
        // 设置日
        int day = now.getDayOfMonth();
        String dayStr = day >= 10 ? "" + day : "0" + day;
        content.setDay(dayStr);
        // 设置农历时间
        ChineseDate chineseDate = new ChineseDate(date);
        String lunar = chineseDate.getChineseMonth() + chineseDate.getChineseDay();
        content.setLunar(lunar);
        // 设置星期
        Week week = DateUtil.dayOfWeekEnum(date);
        String chineseWeekName = ChineseWeek.getName(week);
        content.setWeek(chineseWeekName);
        // 生成并上传图片，返回图片路径
        return generateAndUpload(content);
    }

    /**
     * 生成并上传图片，返回图片路径
     */
    private String generateAndUpload(ShareImgContent content) {
        // 生成图片
        byte[] bytes = KtsShareImgFactory.generate(content);
        // 拼接图片名
        String name = "打卡分享图片-" + content.getUuid() + "-" + System.currentTimeMillis() + ".png";
        // 上传
        return upload(bytes, name);
    }

    private String upload(byte[] bytes, String name) {
        MultipartFile multipartFile = getMultipartFile(bytes, name);
        BaseResponse<String> result = fileFeign.ossUploadByte(multipartFile);
        log.info("上传打卡分享图片, result = {}", JSONObject.toJSONString(result));
        if (result == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "上传打卡分享图片，请求失败");
        } else if (result.getCode() != CodeCons.SUCCESS_CODE) {
            throw new CgzdBaseException(result.getCode(), "上传打卡分享图片请求失败, 原因：" + result.getMsg());
        } else if (StringUtils.isEmpty(result.getData())) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "上传图片后获取图片地址失败");
        }
        return result.getData();
    }

    private MultipartFile getMultipartFile(byte[] bytes, String name) {
        MultipartFile multipartFile;
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
            DiskFileItem fileItem = (DiskFileItem) new DiskFileItemFactory().createItem("file",
                    MediaType.ALL_VALUE, true, name);
            IOUtils.copy(inputStream, fileItem.getOutputStream());
            multipartFile = new CommonsMultipartFile(fileItem);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "构建上传图片参数失败");
        }
        return multipartFile;
    }

    private List<KtsArticlesH5FeignVo> getArticles(List<Integer> articleIds) {
        List<KtsArticlesH5FeignVo> articles = ResultUtil.feignResult(ktsArticlesFeign::getByArticleIds,
                articleIds, "查询文章信息");
        if (CollectionUtils.isEmpty(articles)) {
            return Collections.emptyList();
        }
        return articles;
    }

    @AllArgsConstructor
    @Getter
    enum ChineseWeek {
        /**
         * 周日
         */
        SUNDAY(Week.SUNDAY, "星期日"),
        /**
         * 周一
         */
        MONDAY(Week.MONDAY, "星期一"),
        /**
         * 周二
         */
        TUESDAY(Week.TUESDAY, "星期二"),
        /**
         * 周三
         */
        WEDNESDAY(Week.WEDNESDAY, "星期三"),
        /**
         * 周四
         */
        THURSDAY(Week.THURSDAY, "星期四"),
        /**
         * 周五
         */
        FRIDAY(Week.FRIDAY, "星期五"),
        /**
         * 周六
         */
        SATURDAY(Week.SATURDAY, "星期六");

        private final Week week;

        private final String name;

        public static String getName(Week week) {
            return Arrays.stream(values()).filter(e -> e.week.equals(week)).findFirst().map(ChineseWeek::getName).orElse(null);
        }

    }

}
