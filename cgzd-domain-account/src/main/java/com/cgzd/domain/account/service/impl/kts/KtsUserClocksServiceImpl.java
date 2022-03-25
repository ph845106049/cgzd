package com.cgzd.domain.account.service.impl.kts;

import com.cgzd.common.account.dto.kts.h5.KtsUserClocksDto;
import com.cgzd.common.account.enums.kts.TargetTypeEnum;
import com.cgzd.common.account.vo.kts.user.KtsUserClocksItemVo;
import com.cgzd.common.account.vo.kts.user.KtsUserClocksVo;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.exception.CgzdBaseException;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.common.util.CodeCons;
import com.cgzd.common.util.RedisService;
import com.cgzd.common.util.ResultUtil;
import com.cgzd.domain.account.entity.kts.KtsUserClocks;
import com.cgzd.domain.account.mapper.kts.KtsUserClocksMapper;
import com.cgzd.domain.account.service.kts.KtsUserClocksService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.knowledge.KtsArticlesFeign;
import com.cgzd.knowledge.vo.kts.KtsArticlesH5FeignVo;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-17
 */
@Service
@Slf4j
public class KtsUserClocksServiceImpl implements KtsUserClocksService {

    public static final String REDIS_CLOCK_KEY = "clock_uids_key_v1_";
    /**
     * sql执行结果行数为0
     */
    private final int ROWS_ZERO = 0;

    @Resource
    private KtsUserClocksMapper ktsUserClocksMapper;
    @Resource
    private KtsArticlesFeign ktsArticlesFeign;
    @Resource
    private RedisService redisService;

    @Value("${userdata.defaultAvatar}")
    private String defaultAvatar;

    @Resource
    private KtsUserDataService ktsUserDataService;

    @Override
    public void createKtsUserClocks(KtsUserClocksDto dto) {
        // 校验是否下架
        checkIfExists(dto);
        // 封装实体
        KtsUserClocks ktsUserClocks = transferToInsertObj(dto);
        // 插入
        if (ktsUserClocksMapper.insertSelective(ktsUserClocks) <= ROWS_ZERO) {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"打卡失败");
        }
        // 储存最新打卡的5个用户
        setTopClockUser(dto);
    }

    private void setTopClockUser(KtsUserClocksDto dto) {
        Integer uuid = dto.getUuid();
        String key = getKey(dto);
        List<Integer> cacheUuids = redisService.getCacheList(key);
        LinkedList<Integer> uuids = new LinkedList<>();
        if (!CollectionUtils.isEmpty(cacheUuids)) {
            uuids = Lists.newLinkedList(cacheUuids);
            if (uuids.contains(uuid)) {
                uuids.remove(uuid);
                uuids.push(uuid);
            } else {
                uuids.push(uuid);
                if (uuids.size() > 5) {
                    uuids.removeLast();
                }
            }
            redisService.deleteObject(key);
        } else {
            uuids.push(uuid);
        }
        redisService.setCacheList(key, uuids);
    }

    @NotNull
    private String getKey(KtsUserClocksDto dto) {
        return REDIS_CLOCK_KEY + dto.getTargetId() + "_" + dto.getTargetType();
    }

    private void checkIfExists(KtsUserClocksDto dto) {
        if (dto.getTargetType().equals(TargetTypeEnum.ARTICLE.getCode())) {
            List<KtsArticlesH5FeignVo> articles = getArticles(Collections.singletonList(dto.getTargetId()));
            if (articles.size() <= 0 || Boolean.TRUE.equals(articles.get(0).getIsDel())) {
                throw new CgzdBaseException(CodeCons.ERROR_CODE,"该文章已下架");
            }
        } else {
            throw new CgzdBaseException(CodeCons.ERROR_CODE,"未识别的对象类型");
        }
    }

    private List<KtsArticlesH5FeignVo> getArticles(List<Integer> articleIds) {
        List<KtsArticlesH5FeignVo> articles = ResultUtil.feignResult(ktsArticlesFeign::getByArticleIds,
                articleIds, "查询文章信息");
        if (CollectionUtils.isEmpty(articles)) {
            return Collections.emptyList();
        }
        return articles;
    }

    @Override
    public KtsUserClocksVo getClocks(KtsUserClocksDto dto) {
        // 备注： 此处没有校验权限，是因为文章已设置权限，文章对应的打卡也默认有权限了
        // 校验是否下架
        checkIfExists(dto);
        PageHelper.startPage(1, 100, "created_at desc");
        List<KtsUserClocks> result = ktsUserClocksMapper.selectByTargetIdAndType(dto.getTargetType(), dto.getTargetId());
        KtsUserClocksVo vo = new KtsUserClocksVo();
        // 封装结果
        if (CollectionUtils.isEmpty(result)) {
            vo.setClocks(Collections.emptyList());
        } else {
            // 批量获取用户信息
            List<Integer> uuids = result.stream().map(KtsUserClocks::getUuid).distinct().collect(Collectors.toList());
            Map<Integer, KtsUserDataBaseInfoVo> userMap = getUserMap(uuids);
            // 封装
            List<KtsUserClocksItemVo> clocks = result.stream().map(s -> {
                KtsUserClocksItemVo itemVo = new KtsUserClocksItemVo();
                itemVo.setId(s.getId());
                itemVo.setUuid(s.getUuid());
                itemVo.setContent(s.getContent());
                itemVo.setCreatedAt(s.getCreatedAt());
                Optional.ofNullable(userMap.get(s.getUuid())).ifPresent(u -> itemVo.setRealName(u.getRealName()));
                return itemVo;
            }).collect(Collectors.toList());
            vo.setClocks(clocks);
        }
        // 获取最近点击的5个人的头像
        String key = getKey(dto);
        List<Integer> cacheUuids = redisService.getCacheList(key);
        if (CollectionUtils.isEmpty(cacheUuids)) {
            vo.setTopUsers(Collections.emptyList());
        } else {
            Map<Integer, KtsUserDataBaseInfoVo> userMap = getUserMap(cacheUuids);
            List<KtsUserClocksVo.User> TopUsers = cacheUuids.stream().map(s -> {
                KtsUserClocksVo.User user = new KtsUserClocksVo.User();
                user.setUuid(s);
                Optional.ofNullable(userMap.get(s)).ifPresent(u -> {
                    String avatar = StringUtils.isEmpty(u.getAvatar()) ? defaultAvatar : u.getAvatar();
                    user.setAvatar(avatar);
                });
                return user;
            }).collect(Collectors.toList());
            vo.setTopUsers(TopUsers);
        }
        return vo;
    }

    @NotNull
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


    private KtsUserClocks transferToInsertObj(KtsUserClocksDto dto) {
        KtsUserClocks ktsUserClocks = new KtsUserClocks();
        BeanUtils.copyProperties(dto, ktsUserClocks);
        ktsUserClocks.setContent("完成打卡！");
        LocalDateTime now = LocalDateTime.now();
        ktsUserClocks.setCreatedAt(now);
        ktsUserClocks.setUpdatedAt(now);
        return ktsUserClocks;
    }


}
