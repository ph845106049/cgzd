package com.cgzd.domain.account.convert;

import com.cgzd.common.account.vo.AppCourseCollectionVo;
import com.cgzd.domain.account.entity.AppCourseCollection;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;

/**
 * @Classname AppCourseCollectionsConvert
 * @Author hongyu.guo
 * @Description
 * @Date 2021/12/20 15:56
 */
@Mapper(componentModel = "spring")
public interface AppCourseCollectionsConvert {
    PageInfo<AppCourseCollectionVo> convert(PageInfo<AppCourseCollection> collectionVoPageInfo);
}
