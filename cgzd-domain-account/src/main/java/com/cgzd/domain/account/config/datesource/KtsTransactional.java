package com.cgzd.domain.account.config.datesource;

import org.springframework.core.annotation.AliasFor;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义事务注解 - kts数据库使用此注解实现事务管理，
 *
 * 主数据库继续使用{@link Transactional}
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Transactional(value = "transactionManagerKts",rollbackFor = Exception.class)
public @interface KtsTransactional {

    @AliasFor(annotation =Transactional.class ,attribute = "timeout")
    int timeout() default TransactionDefinition.TIMEOUT_DEFAULT;
}
