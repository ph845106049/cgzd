package com.cgzd.domain.account.service.impl.kts.shareimg.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.util.CodeCons;
import com.cgzd.domain.account.service.impl.kts.shareimg.entity.ShareImgContent;
import sun.awt.CGraphicsEnvironment;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageOutputStream;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public abstract class KtsAbstractShareImgService {

    /**
     * 模板路径-本项目中
     */
    protected abstract String getTemplatePath();

    /**
     * 获取模板文件
     */
    public byte[] getTemplate() {
        // 获取模板路径
        String templatePath = getTemplatePath();
        InputStream templateStream = FileUtil.getInputStream(templatePath);
//        InputStream templateStream = KtsAbstractShareImgService.class.getClassLoader().getResourceAsStream(templatePath);
        if (templateStream == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "未找到模板： " + templatePath);
        }
        return IoUtil.readBytes(templateStream, true);
    }

    public byte[] generate(ShareImgContent content) {
        // 获取模板文件 （未做缓存，考虑到时刻占用内存）
        byte[] templateBytes = getTemplate();
        // 渲染模板
        Image backgroundImage = Toolkit.getDefaultToolkit().createImage(templateBytes);
        BufferedImage background = toBufferedImage(backgroundImage);
        // 模板上渲染数据
        drawImage(content, background);
        // 返回新图片byte数组
        try {
            ByteArrayOutputStream bs = new ByteArrayOutputStream();
            ImageOutputStream imOut = ImageIO.createImageOutputStream(bs);
            ImageIO.write(background, getFormatName(), imOut);
            return bs.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "生成打卡分享图片失败");
        }

    }

    private String getFormatName() {
        String templatePath = getTemplatePath();
        try {
            return templatePath.substring(templatePath.lastIndexOf(".") + 1);
        } catch (Exception e) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "模板文件未找到后缀： templatePath：" + templatePath);
        }
    }

    public abstract void drawImage(ShareImgContent content, BufferedImage background);

    private static BufferedImage toBufferedImage(Image image) {
        if (image instanceof BufferedImage) {
            return (BufferedImage) image;
        }
        image = new ImageIcon(image).getImage();
        BufferedImage bimage = null;
        GraphicsEnvironment ge = CGraphicsEnvironment
                .getLocalGraphicsEnvironment();
        try {
            int transparency = Transparency.OPAQUE;
            GraphicsDevice gs = ge.getDefaultScreenDevice();
            GraphicsConfiguration gc = gs.getDefaultConfiguration();
            bimage = gc.createCompatibleImage(image.getWidth(null),
                    image.getHeight(null), transparency);
        } catch (HeadlessException e) {
//            e.printStackTrace();
        }
        if (bimage == null) {
            int type = BufferedImage.TYPE_INT_RGB;
            bimage = new BufferedImage(image.getWidth(null),
                    image.getHeight(null), type);
        }
        Graphics g = bimage.createGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return bimage;
    }

}
