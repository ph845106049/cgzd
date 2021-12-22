package com.cgzd.domain.account.convert;

import com.cgzd.common.account.vo.AppProjectCollectionVo;
import com.cgzd.domain.account.entity.AppProjectCollection;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @Classname AppProjectCollectionConvert
 * @Author hongyu.guo
 * @Description   项目收藏相关转换类
 * @Date 2021/12/20 15:52
 */
@Mapper(componentModel = "spring")
public interface AppProjectCollectionConvert {

    List<AppProjectCollectionVo> convert(List<AppProjectCollection> collectionVoPageInfo);
}
