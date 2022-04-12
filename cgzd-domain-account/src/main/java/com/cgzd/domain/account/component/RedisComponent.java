package com.cgzd.domain.account.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @author wangnan
 * @create 2022/2/12
 */
@Slf4j
@Component
public class RedisComponent {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    private String appName = "cgzd-account";

    public String getWrapperPrefixKey(String key) {
        return String.format("%s:%s", appName, key);
    }
    public void setKeyStringValue(String key, String value, long timeout, TimeUnit timeUnit){
        ValueOperations<String, String> stringStringValueOperations = stringRedisTemplate.opsForValue();
        stringStringValueOperations.set(key, value, timeout, timeUnit);
    }

    public String getKeyStringValue(String key){
        ValueOperations<String, String> stringStringValueOperations = stringRedisTemplate.opsForValue();
        String v = stringStringValueOperations.get(key);
        return v;
    }

    public boolean setIfAbsent(String key,String value , long timeout,TimeUnit timeUnit) {
        final Boolean isAllowSet = stringRedisTemplate.opsForValue().setIfAbsent(key, value,
                timeout, TimeUnit.SECONDS);
        return isAllowSet;
    }

}
