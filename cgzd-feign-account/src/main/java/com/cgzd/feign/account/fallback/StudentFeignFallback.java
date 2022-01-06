package com.cgzd.feign.account.fallback;

import com.cgzd.common.account.PayAddStudentDto;
import com.cgzd.common.account.vo.MessageStudentVo;
import com.cgzd.common.account.vo.SysStudentItemVo;
import com.cgzd.common.account.vo.SysStudentVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.feign.account.feign.StudentFeign;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

/**
 * @author haoran.wu
 * @Date 2021-11-22

/**
 * @author zxz
 * @Version v1.0
 * @ClassName
 * @Date 2021/9/29 17:35
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Slf4j
@Component
public class StudentFeignFallback implements FallbackFactory<StudentFeign> {

    @Override
    public StudentFeign create(Throwable throwable) {

        log.error("请求学员接口出错: {}", throwable.getMessage());
        return new StudentFeign() {

            @Override
            public BaseResponse<List<SysStudentItemVo>> getStudentsByIdList(List<Long> idList) {
                return null;
            }

            @Override
            public BaseResponse<SysStudentVo> createStudent(PayAddStudentDto payAddStudentDto) {
                return null;
            }

            @Override
            public BaseResponse<SysStudentVo> getStudent(Long userId) {
                return null;
            }

            @Override
            public BaseResponse<List<MessageStudentVo>> getStudentListAll(List<Long> idList) {
                return null;
            }
        };
    }
}
