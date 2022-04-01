/**
 * FileName: SysAccountProductController
 * Author:   lichangtong
 * Date:     2022/3/31 14:04
 * Description: 账户充值商品表
 * History:
 */

package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.SysAccountProductDTO;
import com.cgzd.common.account.vo.SysAccountProductVO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.ISysAccountProductService;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 14:04
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */

@Slf4j
@RestController
@RequestMapping("/accountProduct")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class SysAccountProductController {

    private final ISysAccountProductService sysAccountProductService;

    /**
     * @return
     */
    @PostMapping("/product/list/v1")
    public BaseResponse<List<SysAccountProductVO>> accountProductList(@RequestBody SysAccountProductDTO sysAccountProductDTO) {
        return BaseResponse.success(sysAccountProductService.accountProductList(sysAccountProductDTO));
    }
}
