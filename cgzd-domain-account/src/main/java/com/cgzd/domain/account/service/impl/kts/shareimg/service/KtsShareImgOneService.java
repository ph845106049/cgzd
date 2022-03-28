package com.cgzd.domain.account.service.impl.kts.shareimg.service;

import com.cgzd.domain.account.service.impl.kts.shareimg.entity.Config;
import com.cgzd.domain.account.service.impl.kts.shareimg.entity.FontUtil;
import com.cgzd.domain.account.service.impl.kts.shareimg.entity.ShareImgContent;

import java.awt.*;
import java.awt.image.BufferedImage;

public class KtsShareImgOneService extends KtsAbstractShareImgService {

    @Override
    protected String getTemplatePath() {
        String templatePath = Config.getTemplatePath();
        return templatePath + "/one.png";
    }

    @Override
    public void drawImage(ShareImgContent content, BufferedImage background) {
//        Font regular32 = FontUtil.getFont(FontUtil.FontType.REGULAR, Font.PLAIN, 32);
//        Font heavy150 = FontUtil.getFont(FontUtil.FontType.HEAVY, Font.PLAIN, 150);
//        Font heavy36 = FontUtil.getFont(FontUtil.FontType.HEAVY, Font.PLAIN, 36);
        Font regular32 = new Font(" Noto Sans S Chinese", Font.PLAIN, 32);
        Font heavy150 = new Font("Source Han Serif SC", Font.PLAIN, 150);
        Font heavy36 = new Font("Source Han Serif SC", Font.PLAIN, 36);
//        GraphicsEnvironment localGraphicsEnvironment = GraphicsEnvironment.getLocalGraphicsEnvironment();
//        localGraphicsEnvironment.registerFont(regular32);
//        localGraphicsEnvironment.registerFont(heavy150);
//        localGraphicsEnvironment.registerFont(heavy36);
//        Graphics2D g = localGraphicsEnvironment.createGraphics(background);
        Graphics2D g = background.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        // 设置月日
        g.setFont(heavy150);
        g.setColor(new Color(255, 255, 255));
        // 计算文字长度，计算居中的x点坐标
        g.drawString(content.getMonth(), 116, 230);
        g.drawString(content.getDay(), 116, 447);
        // 设置阴历日期
        g.setFont(heavy36);
        g.drawString(content.getLunar(), 129, 585);
        // 设置星期几
        g.drawString(content.getWeek(), 151, 661);
        // 设置标题
        g.setFont(regular32);
        String title = "《" + content.getTitle() + "》";
        int line = title.length() / 24 + 1;
        int startY = 1235 - 55 * (line - 1);
        for (int i = 0; i < line; i++) {
            int end = i == line - 1 ? title.length() : 24 * (i + 1);
            String substring = title.substring(24 * i, end);
            int startX = i == 0 ? 109 : 119;
            g.drawString(substring, startX, startY);
            startY += 55;
        }
    }
}
