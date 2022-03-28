package com.cgzd.domain.account.service.impl.kts.shareimg.entity;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.IoUtil;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class FontUtil {

    private static final Map<FontType, Font> fontMap;

    static {
        // 初始化字体
        log.info("kts-初始化字体");
        fontMap = new HashMap<>();
        String fontsPath = Config.getFontsPath();

        InputStream regularStream = getInputStream(fontsPath + "/NotoSansHans-Regular.otf", FontType.REGULAR.name());
        createFont(regularStream, FontType.REGULAR);
        IoUtil.close(regularStream);

        InputStream heavyStream = getInputStream(fontsPath + "/SourceHanSerifSC-Heavy.otf", FontType.HEAVY.name());
        createFont(heavyStream, FontType.HEAVY);
        IoUtil.close(heavyStream);

        InputStream mediumStream = getInputStream(fontsPath + "/SourceHanSerifSC-Medium.otf", FontType.MEDIUM.name());
        createFont(mediumStream, FontType.MEDIUM);
        IoUtil.close(mediumStream);

    }

    private static InputStream getInputStream(String fontsPath, String fontName) {
        try {
            return FileUtil.getInputStream(fontsPath);
        } catch (IORuntimeException e) {
            e.printStackTrace();
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未找到【" + fontName + "】字体: " + e.getMessage());
        }
    }

    private static void createFont(InputStream inputStream, FontType fontType) {
        try {
            Font regular = Font.createFont(Font.TRUETYPE_FONT, inputStream);
            fontMap.put(fontType, regular);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "读取【" + fontType.name() + "】字体失败；失败原因：" + e.getMessage());
        } catch (FontFormatException e) {
            e.printStackTrace();
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "创建【" + fontType.name() + "】字体失败；失败原因：" + e.getMessage());
        }

    }

    public static Font getFont(FontType type, int style, float size) {
        Font font = fontMap.get(type);
        if (font == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未识别的字体:" + type.name());
        }
        return font.deriveFont(style, size);
    }

    public enum FontType {
        REGULAR,
        HEAVY,
        MEDIUM,
        ;
    }

}
