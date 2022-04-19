/**
 * FileName: SysAccountBalanceController
 * Author:   lichangtong
 * Date:     2022/3/31 14:00
 * Description: 用户消费明细
 * History:
 */

package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.vo.SysAccountProductVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 14:00
 * @Description <用户消费明细>
 * @Copyright <成功之道>
 */

@Slf4j
@RestController
@RequestMapping("/accountBalance")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SysAccountBalanceController {

}
