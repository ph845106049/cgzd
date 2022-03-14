package com.cgzd;

import com.cgzd.common.util.ApplicationMainStartStyleUtil;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;


/**
 * @author zxz
 * @Version v1.0
 * @ClassName com.cgzd.user.AccountApplication
 * @Date 2021/9/29 13:32
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@SpringBootApplication(proxyBeanMethods = false)
@EnableDiscoveryClient
@EnableFeignClients
public class AccountApplication {
    public static void main(String[] args) {
        ApplicationMainStartStyleUtil.run(AccountApplication.class,args);
    }
}
