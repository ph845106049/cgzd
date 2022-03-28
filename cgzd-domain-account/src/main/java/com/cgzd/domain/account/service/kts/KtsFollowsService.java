package com.cgzd.domain.account.service.kts;


import com.cgzd.common.account.dto.kts.h5.KtsFollowsDto;
import com.cgzd.common.account.vo.kts.user.KtsFollowsH5Vo;
import com.cgzd.common.account.vo.kts.user.KtsFollowsVo;
import com.github.pagehelper.PageInfo;

/**
 * <p>
 * 关注 服务类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
public interface KtsFollowsService {

    /**
    * 根据id查询关注信息
    * @param id 关注id
    * @return KtsFollows
    */
    KtsFollowsVo getKtsFollowsById(Integer id);

    /**
    * 创建关注
    * @param dto 创建dto
    */
    void createKtsFollows(KtsFollowsDto dto);

    void deleteKtsFollows(KtsFollowsDto dto);

    Boolean isFollowing(KtsFollowsDto dto);

    PageInfo<KtsFollowsH5Vo> getFollowers(KtsFollowsDto dto);

    PageInfo<KtsFollowsH5Vo> getFollowing(KtsFollowsDto dto);
}
