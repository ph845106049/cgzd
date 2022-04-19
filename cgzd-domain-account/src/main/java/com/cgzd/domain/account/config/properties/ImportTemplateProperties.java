package com.cgzd.domain.account.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * @author wangnan
 * @create 2022/3/11
 */

@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "kts.template.import")
public class ImportTemplateProperties {
    private String studentUrl;
    private String teacherUrl;
    //咨询师导入模板
    private String consultantUrl;
    //咨询老师导入模板
    private String psyTeacherUrl;

}
