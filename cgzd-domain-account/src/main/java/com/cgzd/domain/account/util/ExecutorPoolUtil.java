package com.cgzd.domain.account.util;

import cn.hutool.json.JSONUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

/**
 * @author wangnan
 * @create 2020/5/28
 */
@Slf4j
@AllArgsConstructor
public class ExecutorPoolUtil {
    private Executor executor;

    public void execute(String caller, Runnable runnable) {
        final String methodName =caller;
    //    final Map<String, String> callerThreadMDC = MDC.getCopyOfContextMap();
        Runnable wrapper = () -> {
            try {
              //  MDC.setContextMap(callerThreadMDC);
                runnable.run();
            } finally {
//                final Map<String, String> copyOfContextMap = MDC.getCopyOfContextMap();
//                if (MapUtils.isNotEmpty(copyOfContextMap)) {
//                    final Set<String> keySet = copyOfContextMap.keySet();
//                    copyOfContextMap.clear();
//                } else {
//                    log.info("[{}] [MDC资源为空] [无需释放] [caller:{}]",
//                            methodName, caller);
//                }
            }
        };
        executor.execute(wrapper);

    }
}
