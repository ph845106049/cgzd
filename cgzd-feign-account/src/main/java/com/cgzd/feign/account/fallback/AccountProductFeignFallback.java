/**
 * FileName: AccountProductFeignFallback
 * Author:   lichangtong
 * Date:     2022/4/1 14:02
 * Description:
 * History:
 */

package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.vo.SysAccountProductVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.AccountProductFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/4/1 14:02
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@Component
public class AccountProductFeignFallback implements FallbackFactory<AccountProductFeign> {
    @Override
    public AccountProductFeign create(Throwable cause) {
        return new AccountProductFeign() {
            @Override
            public BaseResponse<List<SysAccountProductVO>> accountProductList(SysAccountProductDTO sysAccountProductDTO) {
                return null;
            }
        };
    }
}
