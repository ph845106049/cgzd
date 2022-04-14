package com.cgzd.domain.account.service.impl.kts.shareimg.entity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Config {

    /**
     * 图片分享字体路径（默认路径为本地，正式配置放在nacos中）
     */
    private static String fontsPath = "~/data/base-template/fonts";

    /**
     * 图片分享模板路径（默认路径为本地，正式配置放在nacos中）
     */
    private static String templatePath = "~/data/base-template/template";

    @Value("${kts.shareImg.fontsPath:~/data/base-template/fonts}")
    public void setFontsPath(String fontsPath) {
        Config.fontsPath = fontsPath;
    }

    @Value("${kts.shareImg.templatePath:~/data/base-template/template}")
    public void setTemplatePath(String templatePath) {
        Config.templatePath = templatePath;
    }

    public static String getFontsPath() {
        return fontsPath;
    }

    public static String getTemplatePath() {
        return templatePath;
    }
}
