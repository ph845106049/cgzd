package com.cgzd.domain.account.service.impl;

import com.cgzd.common.account.dto.AppFeedbackDto;
import com.cgzd.common.account.dto.AppFeedbackSearchDto;
import com.cgzd.common.account.enums.AppFeedbackTypeEnum;
import com.cgzd.common.account.enums.IEnum;
import com.cgzd.common.account.enums.ProcessingEnum;
import com.cgzd.common.account.vo.AppFeedbackInfoVo;
import com.cgzd.common.account.vo.AppFeedbackSearchVo;
import com.cgzd.common.account.vo.AppFeedbackTypeVo;
import com.cgzd.common.base.RequestInfoUtil;
import com.cgzd.common.util.SnowflakeUtil;
import com.cgzd.domain.account.convert.AppFeedBackConvert;
import com.cgzd.domain.account.entity.AppFeedbackDetail;
import com.cgzd.domain.account.entity.AppFeedbackSearch;
import com.cgzd.domain.account.entity.AppFeedbackSearchResult;
import com.cgzd.domain.account.mapper.AppFeedBackMapper;
import com.cgzd.domain.account.entity.AppFeedback;
import com.cgzd.domain.account.service.AppFeedBackService;
import com.cgzd.domain.account.service.UniqueService;
import com.cgzd.domain.account.util.LocalDateUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @Classname AppFeedBackServiceImpl
 * @Author hongyu.guo
 * @Description 意见反馈相关接口
 * @Date 2021/12/15 15:36
 */
@Service
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppFeedBackServiceImpl implements AppFeedBackService {

    private final AppFeedBackMapper feedBackMapper;

    private final AppFeedBackConvert feedBackConvert;
    @Resource
    private UniqueService uniqueService;

    /**
     * @Description 新增意见反馈接口
     * @param: feedbackDto
     * @return: void
     * @Author: hongyu.guo
     * @Date: 2021/12/15 16:29
     */
    @Override
    public void insertAppFeedback(AppFeedbackDto feedbackDto) {
        //Dto转Entity
        AppFeedback appFeedback = feedBackConvert.convertToEntity(feedbackDto);
        appFeedback.setUserId(RequestInfoUtil.getUserId()).setId(uniqueService.getSnowKey())
                .setCreateTime(LocalDateTime.now()).setUpdateTime(LocalDateTime.now())
                .setCreateUser(RequestInfoUtil.getUserId()).setUpdateUser(RequestInfoUtil.getUserId())
                .setProcessingResult(ProcessingEnum.NOT_DEAL_WITH.getCode());
        //新增
        feedBackMapper.save(appFeedback);
    }

    /**
     * 获取feedback类型
     *
     * @param userId 用户id
     * @return
     */
    @Override
    public List<AppFeedbackTypeVo> getFeedbackTypes(Long userId) {
        List<AppFeedbackTypeVo> result = new ArrayList<>();
        Arrays.stream(AppFeedbackTypeEnum.values()).forEach(f->{
            result.add(new AppFeedbackTypeVo(f.getCode(),f.getMsg()));
        });
        return result;
    }

    /**
     * 获取用户反馈详情
     *
     * @param feedbackId
     * @return
     */
    @Override
    public AppFeedbackInfoVo getFeedbackDetail(Long feedbackId) {
        AppFeedbackDetail detailInfo = feedBackMapper.getFeedbackDetailInfo(feedbackId);
        if (detailInfo != null) {
            AppFeedbackInfoVo vo = new AppFeedbackInfoVo();
            vo.setUserName(detailInfo.getUserName());
            vo.setFeedbackMsg(detailInfo.getFeedbackMsg());
            vo.setUserPhone(detailInfo.getUserPhone());
            vo.setPictureUrl(detailInfo.getPictureUrl());
            vo.setFeedbackType(IEnum.valueOf(AppFeedbackTypeEnum.class,detailInfo.getFeedbackType()).getMsg());
            return vo;
        }
        return null;
    }

    /**
     * 查询用户反馈列表
     *
     * @param dto
     * @return
     */
    @Override
    public PageInfo<AppFeedbackSearchVo> searchFeedbackList(AppFeedbackSearchDto dto) {
        Page<AppFeedbackSearchVo> page = PageHelper.startPage(dto.getPageNum(), dto.getPageSize()).doSelectPage(()->{
        });
        List<AppFeedbackSearchVo> list = searchFeedback(dto);
        page.clear();
        list.forEach(l->{
            page.add(l);
        });

        return page.toPageInfo();
    }

    private List<AppFeedbackSearchVo> searchFeedback(AppFeedbackSearchDto dto){
        AppFeedbackSearch search = new AppFeedbackSearch();
        search.setFeedbackType(dto.getFeedbackType());
        search.setUserName(dto.getUserName());
        List<AppFeedbackSearchResult> searchResults = feedBackMapper.searchFeedbackInfo(search);
        if(!CollectionUtils.isEmpty(searchResults)){
            List<AppFeedbackSearchVo> result = new ArrayList<>(searchResults.size());
            searchResults.forEach(s->{
                AppFeedbackSearchVo vo = new AppFeedbackSearchVo();
                vo.setId(String.valueOf(s.getId()));
                vo.setUserName(s.getUserName());
                vo.setFeedbackType(IEnum.valueOf(AppFeedbackTypeEnum.class,s.getFeedbackType()).getMsg());
                vo.setCreateTime(LocalDateUtil.localDateTime2String(s.getCreateTime()));
                result.add(vo);
            });
            return result;
        }
        return Collections.emptyList();
    }
}
