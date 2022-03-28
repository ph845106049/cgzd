package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.h5.KtsFollowsDto;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.user.KtsFollowsH5Vo;
import com.cgzd.common.account.vo.kts.user.KtsFollowsVo;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.market.Enum.log.SourceTypeEnum;
import com.cgzd.common.util.CodeCons;
import com.cgzd.domain.account.entity.kts.KtsFollows;
import com.cgzd.domain.account.entity.kts.KtsUserCards;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.mapper.kts.KtsFollowsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserCardsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.service.kts.KtsFollowsService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 关注 服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-25
 */
@Service
@Slf4j
public class KtsFollowsServiceImpl implements KtsFollowsService {

    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsFollowsMapper ktsFollowsMapper;
    @Resource
    private KtsUserDataMapper ktsUserDataMapper;
    @Resource
    private KtsUserCardsMapper ktsUserCardsMapper;
    @Resource
    private KtsUserDataService ktsUserDataService;
    @Value("${userdata.defaultAvatar}")
    private String defaultAvatar;

    @Override
    public KtsFollowsVo getKtsFollowsById(Integer id) {
        KtsFollows ktsFollows = ktsFollowsMapper.selectById(id);
        return ktsFollows == null ? null : convertToVo(ktsFollows);
    }

    @Override
    public void createKtsFollows(KtsFollowsDto dto) {
        if (Objects.equals(dto.getUuid(), dto.getToId())) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "不能关注自己");
        }
        // 校验用户是否可以被关注
        checkFollowUser(dto.getToId());
        // 是否关注过
        KtsFollows follows = ktsFollowsMapper.selectByUuidAndToId(dto.getUuid(), dto.getToId());
        if (follows != null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "已经关注了该用户");
        }
        // 封装实体
        KtsFollows ktsFollows = transferToInsertObj(dto);
        // 插入
        if (ktsFollowsMapper.insertSelective(ktsFollows) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "关注用户失败");
        }
    }

    @Override
    public void deleteKtsFollows(KtsFollowsDto dto) {
        // 是否关注过
        KtsFollows follows = ktsFollowsMapper.selectByUuidAndToId(dto.getUuid(), dto.getToId());
        if (follows == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "尚未关注该用户");
        }
        if (ktsFollowsMapper.deleteById(follows.getId()) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "取消关注失败");
        }
    }

    @Override
    public Boolean isFollowing(KtsFollowsDto dto) {
        // 是否关注过
        KtsFollows follows = ktsFollowsMapper.selectByUuidAndToId(dto.getUuid(), dto.getToId());
        return follows != null;
    }

    @Override
    public PageInfo<KtsFollowsH5Vo> getFollowers(KtsFollowsDto dto) {
        // 获取所有关注人
        PageHelper.startPage(dto.getPageNum(), dto.getPageSize());
        List<KtsFollows> follows = ktsFollowsMapper.selectByToId(dto.getToId());
        if (CollectionUtils.isEmpty(follows)) {
            return new PageInfo<>(Collections.emptyList());
        }
        // 查询关注人用户信息
        List<Integer> uuids = follows.stream().map(KtsFollows::getUuid).collect(Collectors.toList());
        Map<Integer, KtsUserDataBaseInfoVo> userMap = getUserMap(uuids);
        // 当前登陆人是否关注此人
        boolean following = follows.stream().anyMatch(s -> s.getUuid().equals(dto.getUuid()));
        // 当前登录人是否被此人关注
        KtsFollows follow = ktsFollowsMapper.selectByUuidAndToId(dto.getToId(), dto.getUuid());
        boolean followedMe = follow != null;
        // 封装返回值
        List<KtsFollowsH5Vo> vos = follows.stream().map(s -> {
            KtsFollowsH5Vo vo = new KtsFollowsH5Vo();
            vo.setUuid(s.getUuid());
            Optional.ofNullable(userMap.get(s.getUuid())).ifPresent(u -> {
                vo.setRealName(u.getRealName());
                vo.setIsNative(KtsSourceEnum.PSY_TEACHER.getName().equals(u.getSource()) ? 1 : 0);
                vo.setAvatar(StringUtils.isEmpty(u.getAvatar()) ? defaultAvatar : u.getAvatar());
            });
            vo.setFollowedAt(s.getCreatedAt());
            if (Objects.equals(dto.getToId(), dto.getUuid())) {
                vo.setFollowing(false);
                vo.setFollowedMe(false);
            } else {
                vo.setFollowing(following);
                vo.setFollowedMe(followedMe);
            }
            return vo;
        }).collect(Collectors.toList());
        PageInfo<KtsFollowsH5Vo> page = new PageInfo<>(vos);
        BeanUtils.copyProperties(follows, vos, "list");
        return page;
    }

    @Override
    public PageInfo<KtsFollowsH5Vo> getFollowing(KtsFollowsDto dto) {
        // 获取所有关注人
        PageHelper.startPage(dto.getPageNum(), dto.getPageSize());
        List<KtsFollows> follows = ktsFollowsMapper.selectByUuid(dto.getUuid());
        if (CollectionUtils.isEmpty(follows)) {
            return new PageInfo<>(Collections.emptyList());
        }
        // 查询关注人用户信息
        List<Integer> uuids = follows.stream().map(KtsFollows::getToId).collect(Collectors.toList());
        Map<Integer, KtsUserDataBaseInfoVo> userMap = getUserMap(uuids);
        // 查询心理老师信息
        Map<Integer, KtsUserCards> userCardMap = getUserCardMap(uuids);
        // 封装返回值
        List<KtsFollowsH5Vo> vos = follows.stream().map(s -> {
            KtsFollowsH5Vo vo = new KtsFollowsH5Vo();
            vo.setUuid(s.getToId());
            Optional.ofNullable(userMap.get(s.getToId())).ifPresent(u -> {
                vo.setRealName(u.getRealName());
                vo.setIsNative(KtsSourceEnum.PSY_TEACHER.getName().equals(u.getSource()) ? 1 : 0);
                vo.setAvatar(StringUtils.isEmpty(u.getAvatar()) ? defaultAvatar : u.getAvatar());
                vo.setIsAvailable(Objects.equals(u.getStatus(), Boolean.TRUE) ? 1 : 0);
            });
            // 封装
            Optional.ofNullable(userCardMap.get(s.getToId())).ifPresent(u -> {
                vo.setTitle(StringUtils.isEmpty(u.getProfessionalTitle()) ? "[]" : u.getProfessionalTitle());
            });
            vo.setFollowedAt(s.getCreatedAt());
            return vo;
        }).collect(Collectors.toList());

        PageInfo<KtsFollowsH5Vo> page = new PageInfo<>(vos);
        BeanUtils.copyProperties(follows, vos, "list");
        return page;
    }

    private Map<Integer, KtsUserCards> getUserCardMap(List<Integer> uuids) {
        if (CollectionUtils.isEmpty(uuids)) {
            return Collections.emptyMap();
        }
        Example example = new Example(KtsUserCards.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("uuid", uuids);
        List<KtsUserCards> ktsUserCards = ktsUserCardsMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsUserCards)) {
            return Collections.emptyMap();
        }
        return ktsUserCards.stream().collect(Collectors.toMap(KtsUserCards::getUuid, s -> s));

    }

    private void checkFollowUser(Integer uuid) {
        KtsUserData user = getUser(uuid);
        if (user == null) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "参数不正确,未识别的用户");
        }
        if (!KtsSourceEnum.CONSULTANT.getName().equals(user.getSource()) &&
                !KtsSourceEnum.PSY_TEACHER.getName().equals(user.getSource()) &&
                !KtsSourceEnum.SUPERVISE.getName().equals(user.getSource())) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE, "参数不正确，此用户不能被关注");
        }
    }

    private KtsUserData getUser(Integer uuid) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("uuid", uuid);
        return ktsUserDataMapper.selectOneByExample(example);
    }

    private Map<Integer, KtsUserDataBaseInfoVo> getUserMap(List<Integer> uuids) {
        if (CollectionUtils.isEmpty(uuids)) {
            return Collections.emptyMap();
        }
        List<KtsUserDataBaseInfoVo> users = ktsUserDataService.getUserDataBaseInfoListByUuids(uuids);
        if (CollectionUtils.isEmpty(users)) {
            return Collections.emptyMap();
        }
        return users.stream().collect(Collectors.toMap(KtsUserDataBaseInfoVo::getUuid, s -> s));
    }

    private KtsFollowsVo convertToVo(KtsFollows ktsFollows) {
        KtsFollowsVo vo = new KtsFollowsVo();
        BeanUtils.copyProperties(ktsFollows, vo);
        return vo;
    }

    private KtsFollows transferToInsertObj(KtsFollowsDto dto) {
        KtsFollows ktsFollows = new KtsFollows();
        BeanUtils.copyProperties(dto, ktsFollows);
        LocalDateTime now = LocalDateTime.now();
        ktsFollows.setCreatedAt(now);
        ktsFollows.setUpdatedAt(now);
        return ktsFollows;
    }

}
