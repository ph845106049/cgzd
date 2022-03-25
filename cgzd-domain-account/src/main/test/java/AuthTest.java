import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.file.feign.FileFeign;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.imageio.stream.ImageOutputStream;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

public class AuthTest {

    @Resource
    private FileFeign fileFeign;

    private static final String SEAL_URL = "https://cgzd-test.oss-cn-beijing.aliyuncs.com/home/cgzd/upload/file/test/1641621175320.png";


    /**
     * 处理证书
     *
     * @return
     * @throws IOException
     */
    public String processAuth(AuthDto dto) {
        //证书url
        StringBuffer authUrl = new StringBuffer();
        try {
            //生成证书
            String tempUrl = "https://cgzd-test.oss-cn-beijing.aliyuncs.com/home/cgzd/upload/file/test/1641633596455.png";
            BufferedImage posterBuffer = buildAuth(dto, tempUrl);
            ByteArrayOutputStream bs = new ByteArrayOutputStream();
            ImageOutputStream imOut = ImageIO.createImageOutputStream(bs);
            ImageIO.write(posterBuffer, "jpg", imOut);
            InputStream inputStream = new ByteArrayInputStream(bs.toByteArray());
            MultipartFile multipartFile = new MockMultipartFile("file", "image.jpg", "text/plain", IOUtils.toByteArray(inputStream));
            //上传图片
            BaseResponse<String> baseResponse = fileFeign.ossUploadByte(multipartFile);
            if (Objects.nonNull(baseResponse) && Objects.nonNull(baseResponse.getData())) {
                String fileUrl = baseResponse.getData();
                authUrl.append(fileUrl);
            } else {
                throw new CgzdBaseException("处理证书 - 异常！");
            }
            return authUrl.toString();
        } catch (Exception e) {
            throw new CgzdBaseException("处理证书 - 异常！");
        }
    }

    /**
     * 生成证书
     *
     * @return
     * @throws IOException
     */
    private BufferedImage buildAuth(AuthDto dto, String certificateUrl) throws IOException {
        //证书原图
        Image backgroundImage = Toolkit.getDefaultToolkit().getImage(new URL(certificateUrl));
        BufferedImage background = toBufferedImage(backgroundImage);
        //加载印章
//        BufferedImage seal = ImageIO.read(new URL(SEAL_URL));
        //以原图片为模板
        Graphics2D g = background.createGraphics();
        AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_GASP);
        g.setComposite(ac);

        // 设置文本样式
        g.setFont(new Font("黑体", Font.PLAIN, 60));
        g.setColor(Color.BLACK);
        // 计算文字长度，计算居中的x点坐标
        g.drawString("兹授权: " + dto.getAgentName(), 360, 1260);

        // 设置文本样式
        g.setFont(new Font("黑体", Font.PLAIN, 60));
        g.setColor(Color.BLACK);
        // 计算文字长度，计算居中的x点坐标
        //
        g.drawString("机构代码 " + dto.getAgentCode() + "为本公司中国科学院心理研究所", 360, 1660);

        // 设置文本样式
        g.setFont(new Font("黑体", Font.PLAIN, 60));
        g.setColor(Color.BLACK);
        g.drawString("授权单位：", 1950, 2960);
        g.drawString("成功之道（北京）教育科技股份有限公司", 1150, 3060);
        return background;
    }

    /**
     * 解决证书合成图片时出现变红
     *
     * @param image
     * @return
     */
    public BufferedImage toBufferedImage(Image image) {
        if (image instanceof BufferedImage) {
            return (BufferedImage) image;
        }
        image = new ImageIcon(image).getImage();
        BufferedImage bimage = null;
        GraphicsEnvironment ge = GraphicsEnvironment
                .getLocalGraphicsEnvironment();
        try {
            int transparency = Transparency.OPAQUE;
            GraphicsDevice gs = ge.getDefaultScreenDevice();
            GraphicsConfiguration gc = gs.getDefaultConfiguration();
            bimage = gc.createCompatibleImage(image.getWidth(null),
                    image.getHeight(null), transparency);
        } catch (HeadlessException e) {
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


    @Data
    @Builder
    public static class AuthDto {

        /**
         * 授权编码
         */
        private String authCode;

        /**
         * 签约开始日期
         */
        private String startDate;

        /**
         * 签约结束日期
         */
        private String endDate;

        /**
         * 代理商名称
         */
        private String agentName;

        /**
         * 代理商机构编码
         */
        private String agentCode;

        /**
         * 项目名称
         */
        private String projectName;

    }
}
