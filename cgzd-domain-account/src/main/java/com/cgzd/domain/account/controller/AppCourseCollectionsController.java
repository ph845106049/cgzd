package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.AppCourseCollectionDto;
import com.cgzd.common.account.vo.AppCollectionStatusVo;
import com.cgzd.common.account.vo.AppCourseCollectionVo;
import com.cgzd.common.account.vo.CollectionCommonVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AppCourseCollectionsService;
import com.cgzd.common.pojo.system.questions.vo.SysQuestionBankVo;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Supplier;

/**
 * @Classname AppCollectionsController
 * @Author hongyu.guo
 * @Description 练习题收藏相关接口
 * @Date 2021/12/17 17:41
 */
@RestController
@RequestMapping("/courseCollection")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppCourseCollectionsController {

    private final AppCourseCollectionsService collectionsService;


    /**
     * @Description 收藏题或取消题
     * @param: collectionDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse
     * @Author: hongyu.guo
     * @Date: 2021/12/18 8:35
     */
    @PostMapping("/collectionCourse")
    public BaseResponse collectionCourse(@RequestBody @Validated AppCourseCollectionDto collectionDto){
        return result(() -> {
            collectionsService.collectionCourse(collectionDto);
            return BaseResponse.success();
        });
    }

    /**
     * @Description 收藏题列表
     * @param: collectionDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.github.pagehelper.PageInfo<com.cgzd.common.account.vo.AppCourseCollectionVo>>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 10:00
     */
    @PostMapping("/selectPageList")
    public BaseResponse<CollectionCommonVo> selectPageList(@RequestBody AppCourseCollectionDto collectionDto){
        return result(() -> BaseResponse.success(collectionsService.selectPageList(collectionDto)));
    }

    /**
     * @Description 收藏题详情
     * @param: collectionDto
     * @return: com.cgzd.knowledge.vo.SysQuestionBankVo
     * @Author: hongyu.guo
     * @Date: 2021/12/18 11:43
     */
    @PostMapping("/selectOneDetail")
    public BaseResponse<SysQuestionBankVo> selectOneDetail(@RequestBody AppCourseCollectionDto collectionDto){
        return result(() -> BaseResponse.success(collectionsService.selectOneDetail(collectionDto)));
    }


    /**
     * @Description  获取收藏状态
     * @param: collectionDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.common.account.vo.AppCollectionStatusVo>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 14:29
     */
    @PostMapping("/getCourseStatus")
    public BaseResponse<AppCollectionStatusVo> getCourseStatus(@RequestBody AppCourseCollectionDto collectionDto){
        return result(() -> BaseResponse.success(collectionsService.getCourseStatus(collectionDto)));
    }


    public <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier){
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }

}
