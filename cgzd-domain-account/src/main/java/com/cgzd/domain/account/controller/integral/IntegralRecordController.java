package com.cgzd.domain.account.controller.integral;

import com.alibaba.fastjson.JSON;
import com.cgzd.common.account.dto.IntegralListQueryDTO;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.integral.IIntegralRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : fht
 * @date : 2021/11/17 10:39
 * @description : 积分记录 - IntegralRecordController
 */
@Slf4j
@RestController
@RequestMapping("/integral/record")
public class IntegralRecordController {

    @Autowired
    private IIntegralRecordService integralRecordService;


    /**
     * 列表查询
     *
     * @param queryDTO
     * @return
     */
    @PostMapping(value = "list/v1")
    public BaseResponse list(@RequestBody @Validated IntegralListQueryDTO queryDTO) {
        log.info("IntegralRecordController list - queryDTO : {}", JSON.toJSONString(queryDTO));
        return integralRecordService.selectList(queryDTO);
    }

}
