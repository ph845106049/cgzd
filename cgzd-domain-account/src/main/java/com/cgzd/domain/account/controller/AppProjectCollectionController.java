package com.cgzd.domain.account.controller;

import com.cgzd.common.account.dto.AppProjectCollectionDto;
import com.cgzd.common.account.vo.AppCollectionStatusVo;
import com.cgzd.common.account.vo.AppProjectCollectionVo;
import com.cgzd.common.account.vo.CollectionCommonVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.AppProjectCollectionService;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.function.Supplier;

/**
 * @Classname AppProjectCollectionController
 * @Author hongyu.guo
 * @Description 项目收藏相关接口
 * @Date 2021/12/18 12:52
 */
@RestController
@RequestMapping("/projectCollection")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppProjectCollectionController {

    private final AppProjectCollectionService collectionService;

    /**
     * @Description 收藏项目或取消项目
     * @param: collectionDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse
     * @Author: hongyu.guo
     * @Date: 2021/12/18 8:35
     */
    @PostMapping("/collectionProject")
    public BaseResponse collectionProject(@RequestBody @Validated AppProjectCollectionDto collectionDto){
        return result(() -> {
            collectionService.collectionProject(collectionDto);
            return BaseResponse.success();
        });
    }

    /**
     * @Description 项目列表
     * @param: collectionDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.github.pagehelper.PageInfo<com.cgzd.common.account.vo.AppProjectCollectionVo>>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 14:51
     */
    @PostMapping("/selectPageList")
    public BaseResponse<CollectionCommonVo> selectPageList(@RequestBody AppProjectCollectionDto collectionDto){
        return result(() -> BaseResponse.success(collectionService.selectPageList(collectionDto)));
    }

    /**
     * @Description 获取项目详情(这里只是判读，详情需要前端调用其他服务)
     * @param: collectionDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.common.account.vo.AppProjectCollectionVo>
     * @Author: hongyu.guo
     * @Date: 2021/12/18 15:10
     */
    @PostMapping("/selectOneDetail")
    public BaseResponse<AppProjectCollectionVo> selectOneDetail(@RequestBody AppProjectCollectionDto collectionDto){
        return result(() -> {
            collectionService.selectOneDetail(collectionDto);
            return BaseResponse.success();
        });
    }

    /**
     * @Description 获取收藏状态
     * @param: collectionDto
     * @return: com.cgzd.common.pojo.base.vo.BaseResponse<com.cgzd.common.account.vo.AppCollectionStatusVo>
     * @Author: hongyu.guo
     * @Date: 2021/12/20 8:41
     */
    @PostMapping("/getProjectStatus")
    public BaseResponse<AppCollectionStatusVo> getProjectStatus(@RequestBody AppProjectCollectionDto collectionDto){
        return result(() -> BaseResponse.success(collectionService.getProjectStatus(collectionDto)));
    }


    public <T> BaseResponse<T> result(Supplier<BaseResponse<T>> supplier){
        try {
            return supplier.get();
        } catch (CgzdBaseException e) {
            return BaseResponse.error(e.getErrorCode(), e.getMessage());
        }
    }


}
