package com.cgzd.domain.account.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

import static java.lang.String.format;
import static org.springframework.transaction.support.TransactionSynchronization.STATUS_COMMITTED;
import static org.springframework.transaction.support.TransactionSynchronization.STATUS_ROLLED_BACK;
import static org.springframework.transaction.support.TransactionSynchronization.STATUS_UNKNOWN;

/**
 * @author wangnan
 * @create 2022/2/21
 */
@Slf4j
@Component
public class TransactionCommitHandlerComponent {

    private final Map<Integer, String> stateDescMap = new HashMap<>();

    @PostConstruct
    public void init() {
        final String methodName = "事务提交Handler组件初始化";
        stateDescMap.put(STATUS_COMMITTED, "已提交状态");
        stateDescMap.put(STATUS_ROLLED_BACK, "回滚状态");
        stateDescMap.put(STATUS_UNKNOWN, "未知状态,可能系统错误");
        log.info("[{}] [初始化] [完成]", methodName);
    }

    public static interface TransactionCommitHandlerCallBack {
        void run();

        /**
         * @return
         */
        default String getTrackInfo() {

            return "未指定业务跟踪信息";
        }
    }

    public void handle(final Runnable runnable, String trackInfo) {
        final String methodName = "尝试在事务提交后执行";
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            log.info("[{}] [当前开启事务] [trackInfo：{}]", methodName, trackInfo);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCompletion(int state) {
                    String stateDesc = stateDescMap.get(STATUS_COMMITTED);
                    log.info("[{}] [当前开启事务] [transactionStateDesc:{}] [trackInfo:{}]", methodName, stateDesc, trackInfo);
                    switch (state) {
                        case STATUS_COMMITTED:
                            try {
                                runnable.run();
                                log.info("[{}] [完成] [当前开启事务] [transactionStateDesc:{}] [trackInfo:{}]", methodName, stateDesc, trackInfo);
                            } catch (Exception e) {
                                String errorMsg = format("[%s] [异常] [当前开启事务] [transactionStateDesc:%s] [trackInfo:%s]", methodName, stateDesc, trackInfo);
                                log.error(errorMsg, e);
                            }
                            break;
                    }
                }

            });
        } else {
            try {
                runnable.run();
                log.info("[{}] [完成] [当前未启动事务] [trackInfo：{}]", methodName, trackInfo);
            } catch (Exception e) {
                String errorMsg = format("[%s] [异常] [当前未启动事务] [trackInfo:%s]", methodName, trackInfo);
                log.error(errorMsg, e);
            }
        }
    }
}
