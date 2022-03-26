package com.cgzd;

import com.cgzd.common.util.ApplicationMainStartStyleUtil;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;

/**
 * @author zxz
 * @Version v1.0
 * @ClassName com.cgzd.user.AccountApplication
 * @Date 2021/9/29 13:32
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
//@ComponentScan(excludeFilters ={@ComponentScan.Filter(type = FilterType.CUSTOM,classes = com.cgzd.dictionary.utils.SpringBeanUtil.class)} )
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(excludeFilters = { @Filter(type = FilterType.CUSTOM, classes = TypeExcludeFilter.class),
        @Filter(type = FilterType.CUSTOM, classes = AutoConfigurationExcludeFilter.class),
        @Filter(type = FilterType.ASSIGNABLE_TYPE,classes = {com.cgzd.dictionary.utils.SpringBeanUtil.class})
})
@org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
//@SpringBootApplication(proxyBeanMethods = false)
@EnableDiscoveryClient
@EnableFeignClients


public class AccountApplication {
    public static void main(String[] args) {
        ApplicationMainStartStyleUtil.run(AccountApplication.class,args);
    }
}
