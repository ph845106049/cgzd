package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.TrainingBackgroundDo;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantAddParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantInfoParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantTrainingBackgroundDto;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.ConsultantDetailVo;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.dictionary.vo.kts.KtsDictsItemVo;
import com.cgzd.domain.account.component.RedisComponent;
import com.cgzd.domain.account.component.TransactionCommitHandlerComponent;
import com.cgzd.domain.account.component.kts.KtsDictionaryComponent;
import com.cgzd.domain.account.component.kts.KtsOrgComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
import com.cgzd.domain.account.component.kts.KtsRoleComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsHasDicts;
import com.cgzd.domain.account.entity.kts.KtsUserCards;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.exception.KtsRepeatException;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDictsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserCardsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendConsultantService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.BCryptUtils;
import com.cgzd.domain.account.util.Commons;
import com.cgzd.domain.account.util.EntityUtil;
import com.cgzd.domain.account.util.JacksonUtils;
import com.cgzd.domain.account.util.kts.ConsultantUtils;
import com.cgzd.domain.account.util.kts.KtsUserDataUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * 咨询师后台管理
 * @author wangnan
 * @create 2022/3/14
 */
@Validated
@Service
public class BackendConsultantServiceImpl extends BackendUserSupport implements BackendConsultantService {
//
//    @Resource
//    private KtsUserDataMapper ktsUserDataMapper;
//    @Resource
//    private KtsUsersMapper ktsUsersMapper;

    @Resource
    private RedisComponent redisComponent;
//    @Resource
//    private KtsUserService ktsUserService;
//    @Resource
//    private KtsUserDataService userDataService;
    @Resource @Lazy
    private BackendConsultantService self;
    @Resource
    private KtsUserCardsMapper ktsUserCardsMapper;
    @Resource
    private KtsHasDictsMapper ktsHasDictsMapper;
    @Resource
    private KtsDictionaryComponent ktsDictionaryComponent;
    @Resource
    private KtsOrgComponent ktsOrgComponent;
    @Resource
    private KtsBackendUserSearchMapper ktsBackendUserSearchMapper;
    @Resource
    private KtsRoleComponent ktsRoleComponent;
    @Resource
    private KtsRegionComponent ktsRegionComponent;
    @Resource
    private TransactionCommitHandlerComponent transactionHandlerComponent;
    private LinkedHashMap<String, Function<ImportErrorRecord<ConsultantExcelImportParam>,String>> downloadExcelFieldLinkedMapping = new LinkedHashMap<>();
    private List<String> downloadExcelTitleNameList = new ArrayList<>();
    @Data
    private static class ImportErrorRecord<E> {
        private E target;
        private String errorInfo;
    }

    private  List<KtsHasDicts> getHashDictsListByUUid(Integer uuid){
        Example example = new Example(KtsHasDicts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("modelId", uuid);
        criteria.andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        List<KtsHasDicts> ktsHasDicts = ktsHasDictsMapper.selectByExample(criteria);
        return ktsHasDicts;
    }
    private List<KtsUserCards> getUserCardListByUuid(Collection<Integer> uuids){
        Example example = new Example(KtsUserCards.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("uuid", uuids);
        List<KtsUserCards> ktsUserCards = ktsUserCardsMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsUserCards)) {
            return new ArrayList<>();
        }
        return ktsUserCards;
    }
    @Data
    private static class CheckInfo<E> {
        private List<ImportErrorRecord<E>> errorRecordList = new ArrayList<>();
        private List<ConsultantExcelImportParam> validList;
        private boolean isFail;
        private String failMsg;

        public boolean isContainErrorRecord() {
            return CollectionUtils.isNotEmpty(errorRecordList);
        }
    }

    /**
     * 添加咨询师
     *
     * @param consultantAddParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> add(ConsultantAddParam consultantAddParam) {
         final String methodName = "添加心理咨询师";
        KtsUsers adminUser = createAdminUser(consultantAddParam);
        Integer userId = adminUser.getId();
        Integer userDataId = createUserDataForConsultant(consultantAddParam, userId);
        String realName = consultantAddParam.getRealName();

        //用户与字典关系
        saveHasDicts(consultantAddParam,userDataId);
        //创建咨询师名片
        saveUserCards(realName,consultantAddParam,userDataId);
        String trackInfo =methodName.concat(format("-userId:%s",userId));
        //只有在事务成功提交后执行
        transactionHandlerComponent.handle(() -> {
            BaseResponse baseResponse = ktsRoleComponent.grantUserConsultantRole(userId);
            log.info("[{}] [添加咨询师角色] [baseResponse:{}] [userId:{}]", methodName, JSONUtil.toJsonStr(baseResponse), userId);
        }, trackInfo);
        return BaseResponse.success(true);
    }

    /**
     * 创建咨询关联的字典信息
     * @param consultantAddParam
     * @param userDataId
     */
    private void saveHasDicts(ConsultantInfoParam consultantAddParam, Integer userDataId) {
         final String methodName = "保存咨询老师与关联字典信息的关系";
        LinkedHashSet<String> skills = consultantAddParam.getSkills();
        Example example = new Example(KtsHasDicts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("modelId", userDataId);
        criteria.andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        int del_state = ktsHasDictsMapper.deleteByExample(example);

        List<Integer> dictIdList = ktsDictionaryComponent.getIdListByCodes(skills);
        for (Integer dictId : dictIdList) {
            KtsHasDicts ktsHasDicts = new KtsHasDicts();
            ktsHasDicts.setDictId(dictId);
            ktsHasDicts.setModelType(KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
            ktsHasDicts.setModelId(userDataId);
            int i = ktsHasDictsMapper.insertSelective(ktsHasDicts);
        }
    }

    private List<TrainingBackgroundDo> convertTrainingBackgroundDto( List<ConsultantTrainingBackgroundDto> dtos){
        if (CollectionUtils.isEmpty(dtos)) {
            return new ArrayList<>();
        }
        List<TrainingBackgroundDo> dos = new ArrayList<>(dtos.size());
        for (ConsultantTrainingBackgroundDto dto : dtos) {
            TrainingBackgroundDo trainingBackgroundDo = new TrainingBackgroundDo();
            trainingBackgroundDo.setStart_at(dto.getStartDate());
            trainingBackgroundDo.setEnd_at(dto.getEndDate());
            trainingBackgroundDo.setOrgname(dto.getOrgName());
            trainingBackgroundDo.setTitle(dto.getTitleName());
            dos.add(trainingBackgroundDo);
        }
        return dos;
    }

    /**
     * 创建咨询师的名片信息
     * @param consultantInfoParam
     */
    private void saveUserCards(String realName,ConsultantInfoParam consultantInfoParam, Integer userDataId) {
        //机构Id
        Integer orgId = consultantInfoParam.getOrgId();
        String orgName = ktsOrgComponent.getOrgName(orgId);
        //教育背景
        String education = consultantInfoParam.getEducation();
        // 咨询寄语
        String message = consultantInfoParam.getMessage();
        //个人简介
        String summary = consultantInfoParam.getSummary();
        //上传的资质图片URL地址
        LinkedHashSet<String> naturals = consultantInfoParam.getNaturals();
        //专业职称
        LinkedHashSet<String> professionalTitles = consultantInfoParam.getProfessionalTitles();
        //受训背景
        List<ConsultantTrainingBackgroundDto> trainingBackgrounds = consultantInfoParam.getTrainingBackgrounds();
        List<TrainingBackgroundDo> trainingBackgroundDoList = convertTrainingBackgroundDto(trainingBackgrounds);
        String professionalTitlesJson = JSONUtil.toJsonStr(professionalTitles);
        //专业技能 对应字典表的code值
        LinkedHashSet<String> skills = consultantInfoParam.getSkills();
        //根据stills 获得对应的中文名描述
        List<KtsDictsItemVo> ktsDictionaryList = ktsDictionaryComponent.getKtsDictsItemListByCodes(skills);
        List<KtsDictsItemVo> ktsDictsItemVos = Optional.ofNullable(ktsDictionaryList).orElse(new ArrayList<>());
        List<String> skillLabels = new ArrayList<>(5);
        List<Integer> skillIdList = new ArrayList<>(5);

        for (KtsDictsItemVo ktsDictsItemVo : ktsDictsItemVos) {
            skillLabels.add(ktsDictsItemVo.getName());
            skillIdList.add(ktsDictsItemVo.getId());
        }

        KtsUserCards ktsUserCards = new KtsUserCards();
        ktsUserCards.setUuid(userDataId);

        ktsUserCards.setOrgId(orgId);
        ktsUserCards.setOrgName(orgName);
        // 咨询寄语
        ktsUserCards.setMessage(message);
        //个人简介
        ktsUserCards.setSummary(summary);
        //教育背景
        ktsUserCards.setEducation(education);
        //专业技能 对应字典表的code值
        String skillsJson = JSONUtil.toJsonStr(skills);
        ktsUserCards.setSkills(skillsJson);
        //专业技能 对应字典表的name
        ktsUserCards.setSkillLabels(JSONUtil.toJsonStr(skillLabels));
        //专业职称
        ktsUserCards.setProfessionalTitle(professionalTitlesJson);
        ktsUserCards.setCustomProfessionalTitle(professionalTitlesJson);
        //上传的资质图片URL地址
        ktsUserCards.setNatural(JSONUtil.toJsonStr(naturals));
        int completeRate = ConsultantUtils.consultantCompleteRate(realName, professionalTitlesJson, summary, skillsJson, "",
                message, KtsSourceEnum.CONSULTANT.getName());
        ktsUserCards.setCompleteRate(completeRate);
        ktsUserCards.setViewNum(0);
        //受训背景
        ktsUserCards.setTrain(JacksonUtils.toJSONString(trainingBackgroundDoList));

        Example where = new Example(KtsUserCards.class);
        Example.Criteria criteria = where.createCriteria();
        criteria.andEqualTo("uuid",userDataId);
        PageHelper.startPage(1, 1);
        List<KtsUserCards> searchList = ktsUserCardsMapper.selectByExample(where);
        EntityUtil.setEntityUpdateDate(ktsUserCards);
        if (CollectionUtils.isEmpty(searchList)) {
            EntityUtil.setEntityCreateUpdateDate(ktsUserCards);
            int i = ktsUserCardsMapper.insertSelective(ktsUserCards);
        } else {
            int i = ktsUserCardsMapper.updateByExampleSelective(ktsUserCards, where);
        }

    }

    /**
     * 获得详情
     *
     * @param consultantUuid
     */
    @Override
    public BaseResponse<ConsultantDetailVo> getDetail(Integer consultantUuid) {
        final String methodName = "根据咨询师的uuid查询详情";
        log.info("[{}] [请求参数] [consultantUuid:{}]", methodName, consultantUuid);
        KtsUserData ktsUserData = userDataService.getUserDataByUserIdWithSource(consultantUuid);
        if (Objects.isNull(ktsUserData)) {
            String warnMsg = "未找到uuid数据";
            log.warn("[{}] [结束] [{}] [consultantUuid:{}]", methodName, warnMsg, consultantUuid);
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warnMsg);
        }
        Integer userId = ktsUserData.getUserId();
        Integer uuid = ktsUserData.getUuid();
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        if (Objects.isNull(ktsUsers)) {
            String warnMsg = "未找到users信息";
            log.warn("[{}] [结束] [{}] [consultantUuid:{}]", methodName, warnMsg, consultantUuid);
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warnMsg);
        }
        String regionTreePath = ktsUserData.getRegionTreePath();
        ConsultantDetailVo detailVo = new ConsultantDetailVo();
        detailVo.setUuid(uuid);
        detailVo.setRealName(ktsUserData.getRealname());
        detailVo.setGender(ktsUserData.getSex().intValue());
        detailVo.setPhone(ktsUsers.getPhone());
        detailVo.setIdCard(ktsUserData.getIdcard());
        detailVo.setBirthday(ktsUserData.getBirthday());
        detailVo.setAvatar(ktsUserData.getAvatar());
        detailVo.setLoginName(ktsUsers.getUsername());
        KtsUserDataUtil.convertRegionTreePathToList(regionTreePath,detailVo::setRegionCodes);
        //通过userCard获得
        List<KtsUserCards> userCardList= getUserCardListByUuid(Lists.newArrayList(uuid));
        KtsUserCards userCard = null;
        if (CollectionUtils.isNotEmpty(userCardList)) {
            userCard = userCardList.get(0);
        }
        if (userCard != null) {
            String professionalTitle = Commons.getEmptyJsonArrayStrWhenValueIsEmpty(userCard.getProfessionalTitle());
            List<String> professionalTitles = JSONUtil.toList(professionalTitle, String.class);
            String skills = Commons.getEmptyJsonArrayStrWhenValueIsEmpty(userCard.getSkills());
            List<String>  skillCodes=JSONUtil.toList(skills, String.class);
            String natural = Commons.getEmptyJsonArrayStrWhenValueIsEmpty(userCard.getNatural());
            List<String> naturals =JSONUtil.toList(natural, String.class);
            String train = Commons.getEmptyJsonArrayStrWhenValueIsEmpty(userCard.getTrain());
            List<TrainingBackgroundDo> trainingBackgroundsDos=JacksonUtils.toBean(train, new TypeReference<List<TrainingBackgroundDo>>() {});
            List<ConsultantTrainingBackgroundDto> trainingBackgrounds =trainingBackgroundsDos.stream().map(item->{
                ConsultantTrainingBackgroundDto dto = new ConsultantTrainingBackgroundDto();
                dto.setStartDate(item.getStart_at());
                dto.setEndDate(item.getEnd_at());
                dto.setOrgName(item.getOrgname());
                dto.setTitleName(item.getTitle());
                return dto;
            }).collect(Collectors.toList());
            detailVo.setOrgId(userCard.getOrgId());
            detailVo.setProfessionalTitles(professionalTitles);
            detailVo.setSkillCodes(skillCodes);
            detailVo.setMessage(userCard.getMessage());
            detailVo.setSummary(userCard.getSummary());
            detailVo.setNaturals(naturals);
            detailVo.setEducation(userCard.getEducation());
            detailVo.setTrainingBackgrounds(trainingBackgrounds);
        }
        return BaseResponse.success(detailVo);
    }

    /**
     * 编辑
     *
     * @param consultantUpdateParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> editDetail(ConsultantUpdateParam consultantUpdateParam) {
         final String methodName = "编辑咨询师信息";
        Integer uuid = consultantUpdateParam.getUuid();
        KtsUserData userData = userDataService.getUserDataByUserIdWithSource(uuid);
        Integer userId = userData.getUserId();
        String loginName = consultantUpdateParam.getLoginName();
        String realName = consultantUpdateParam.getRealName();
        //更新登录名
        BaseResponse<Boolean> baseResponse = ktsUserService.updateUserNameByUserId(userId, loginName);
        if (!Boolean.TRUE.equals(baseResponse.getData())) {
               log.warn("[{}] [结束] [baseResponse:{}] [consultantUpdateParam:{}]",
                       methodName,JSONUtil.toJsonStr(baseResponse),JSONUtil.toJsonStr(consultantUpdateParam));
            return baseResponse;
        }
        String phone = consultantUpdateParam.getPhone();

        KtsUsers ktsUsers = ktsUserService.getUsersByPhone(phone);
        //判断手机号是否存在
        if (ktsUsers!=null && !ktsUsers.getId().equals(userId)) {
            String warnMsg = format("%s,手机号已存在",phone);
            log.warn("[{}] [结束] [{}] [consultantUpdateParam:{}]",
                    methodName,warnMsg,JSONUtil.toJsonStr(consultantUpdateParam));
            return BaseResponse.errorWithData(CodeConsEnum.Fail_CODE.getCode(), false,warnMsg);
        }
        ktsUserService.updateUserPhoneByUserId(userId,phone);
        updateUserData(uuid, consultantUpdateParam);
        saveUserCards(realName,consultantUpdateParam,uuid);
        saveHasDicts(consultantUpdateParam,uuid);
        return BaseResponse.success(true);
    }

    private void updateUserData(Integer uuid,ConsultantUpdateParam consultantAddParam ){
         final String methodName = "更新咨询师UserData信息";
        Integer orgId = consultantAddParam.getOrgId();
        KtsOrgComponent.FeignOrgInfo orgInfo = ktsOrgComponent.getOrgInfoMapById(orgId);
        if (orgInfo == null) {
            String errorDesc = "机构信息未找到";
            RuntimeException exception = new RuntimeException(errorDesc);
            String errorMsg = format("[%s] [异常] [%s] [orgId:%s] [consultantAddParam:%s]", methodName, errorDesc,orgId,JSONUtil.toJsonStr(consultantAddParam));
            log.error(errorMsg, exception);
            throw exception;
        }
        String realName = consultantAddParam.getRealName();
        String officeTreePath = orgInfo.getOfficeTreePath();
        Integer officeId = orgInfo.getOfficeId();
        KtsUserData updateData = new KtsUserData();
        EntityUtil.setEntityUpdateDate(updateData);
        updateData.setUuid(uuid);
        updateData.setRealname(realName);
        updateData.setOfficeId(officeId);
        updateData.setOfficeTreePath(officeTreePath);
        updateData.setSex(consultantAddParam.getGender().byteValue());
        updateData.setAvatar(consultantAddParam.getAvatar());
        updateData.setSex(consultantAddParam.getGender().byteValue());
        updateData.setBirthday(consultantAddParam.getBirthday());
        fillRegionInfo(updateData, consultantAddParam);

        int i = ktsUserDataMapper.updateByPrimaryKeySelective(updateData);
    }

    /**
     * 搜索
     *
     * @param consultantSearchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<ConsultantSearchResultDto>> query(ConsultantSearchParam consultantSearchParam) {
         final String methodName = "咨询师列表查询操作";
        consultantSearchParam.setSource(KtsSourceEnum.CONSULTANT.getName());
        consultantSearchParam.genRegionTreePath();
        consultantSearchParam.setRealName(StringUtils.trim(consultantSearchParam.getRealName()));
        consultantSearchParam.setPhone(StringUtils.trim(consultantSearchParam.getPhone()));
           log.info("[{}] [请求参数] [consultantSearchParam:{}]", methodName,JSONUtil.toJsonStr(consultantSearchParam));
        Page<ConsultantSearchResultDto> page = PageHelper.startPage(consultantSearchParam.getPageNum(), consultantSearchParam.getPageSize(), "uuid desc");
        List<ConsultantSearchResultDto> searchResult = ktsBackendUserSearchMapper.searchConsultantUserDataWithUsers(consultantSearchParam);
        setFillSearchInfo(searchResult);
        PageResult<ConsultantSearchResultDto> pageResult = new PageResult<>();
        pageResult.setTotal(page.getTotal());
        pageResult.setList(searchResult);
        return BaseResponse.success(pageResult);
    }

    private void setFillSearchInfo(List<ConsultantSearchResultDto> searchResult) {
         final String methodName = "查询结果信息填充UserCard信息";
        if (CollectionUtils.isEmpty(searchResult)) {
            return;
        }
        Map<Integer, ConsultantSearchResultDto> map = searchResult.stream().collect(Collectors.toMap(ConsultantSearchResultDto::getUuid, Function.identity(), (o, n) -> n));
        Set<Integer> uuidSet = map.keySet();
        List<KtsUserCards> userCardList = getUserCardListByUuid(uuidSet);
        if (CollectionUtils.isEmpty(userCardList)) {
               log.warn("[{}] [结束] [未获得userCard集合] [uuidSet:{}]", methodName,JSONUtil.toJsonStr(uuidSet));
            return ;
        }
        Map<Integer, KtsUserCards> userCardMap = userCardList.stream().collect(Collectors.toMap(KtsUserCards::getUuid, Function.identity(), (o, n) -> o));
        map.values().forEach(searchResultDto -> {
            Integer uuid = searchResultDto.getUuid();
            String realName = searchResultDto.getRealName();
            KtsUserCards userCard = userCardMap.get(uuid);
            if (userCard == null) {
                log.warn("[{}] [跳过] [未找到userCard信息] [uuid:{}] [realName:{}]",
                        methodName, uuid, realName);
                return;
            }
            String orgName = userCard.getOrgName();
            String skillLabels = userCard.getSkillLabels();
            if (StringUtils.isBlank(skillLabels)) {
                skillLabels = "[]";
            }
            List<String> skillNames = JSONUtil.toList(skillLabels, String.class);

            searchResultDto.setSkillNames(skillNames);
            searchResultDto.setOrgName(orgName);
        });
    }

    /**
     * 批量导入
     *
     * @param importParams
     * @param userId
     * @return
     */
    @Override
    public BaseResponse<ImportResultData> batchCreateForImportExcel(List<ConsultantExcelImportParam> importParams, Integer userId) {
        ImportResultData importResultData = new ImportResultData();
        KtsUsers ktsUsers = getUserById(userId.intValue());

        if (CollectionUtils.isEmpty(importParams)) {
            String warnMsg = "参数数据为空";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        //检查字段
        CheckInfo<ConsultantExcelImportParam> filedCheckInfo = checkImportExcelField(importParams);
        List<ImportErrorRecord<ConsultantExcelImportParam>> importFieldErrorRecords = filedCheckInfo.getErrorRecordList();
        if (filedCheckInfo.isFail()) {
            String failMsg = filedCheckInfo.getFailMsg();
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), failMsg);
        }
        //处理数据
        List<ConsultantExcelImportParam> passList = filedCheckInfo.getValidList();
        //全都没有通过字段信息检查
        if (CollectionUtils.isEmpty(passList)) {
            progressSaveErrorRecordInfo(filedCheckInfo.getErrorRecordList(), importResultData, userId);
            return BaseResponse.success(importResultData);
        }
        //验证待导入的数据有效性
        CheckInfo<ConsultantExcelImportParam> dataCheckInfo = checkImportExcelData(passList);
        List<ConsultantExcelImportParam> validList = dataCheckInfo.getValidList();
        List<ImportErrorRecord<ConsultantExcelImportParam>> importDataErrorRecords = dataCheckInfo.getErrorRecordList();
        for (int i = 0; i < validList.size(); i++) {
            ConsultantExcelImportParam consultantExcelImportParam = validList.get(i);
            //todo: 导入数据处理
           // self.add(addParam);
        }

        if (dataCheckInfo.isContainErrorRecord()) {
            List<ImportErrorRecord<ConsultantExcelImportParam>> mergeErrorRecordList = new ArrayList<>(200);
            mergeErrorRecordList.addAll(importFieldErrorRecords);
            mergeErrorRecordList.addAll(importDataErrorRecords);
            progressSaveErrorRecordInfo(mergeErrorRecordList, importResultData, userId);
        }

        return BaseResponse.success(importResultData);
    }

    /**
     * 下载批量导入错误信息
     *
     * @param outputStream
     * @param downloadKey
     * @param userId
     * @throws Exception
     */
    @Override
    public void downloadImportErrorInfoExcel(OutputStream outputStream, String downloadKey, Integer userId) throws Exception {

    }

    /**
     * 重置密码
     *
     * @param uuid
     * @return
     */
    @Override
    public BaseResponse<Boolean> resetPassword(Integer uuid) {
         final String methodName = "咨询师重置密码";
        KtsUserData userData = userDataService.getUserDataByUserIdWithSource(uuid);
        if (userData == null) {
            String warmMsg = "被重置的用户信息未找到";
               log.warn("[{}] [结束] [{}] [uuid:{}]", methodName,warmMsg,uuid);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warmMsg);
        }
        Integer userId = userData.getUserId();
        String realname = userData.getRealname();
        KtsUsers ktsUsers = new KtsUsers();
        String resetPassword = "admin";
        String hashpw = BCryptUtils.hashpw(resetPassword);
        ktsUsers.setPassword(hashpw);
        EntityUtil.setEntityUpdateDate(ktsUsers);

        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("id", userId);
        int i = ktsUsersMapper.updateByExampleSelective(ktsUsers,example);
           log.info("[{}] [完成] [state:{}] [realname:{}] [uuid:{}] [userId:{}] [hashpw:{}]", methodName,i,realname,uuid,userId,hashpw);
        return BaseResponse.success(true);
    }

    private KtsUsers createAdminUser(ConsultantAddParam consultantAddParam) {
        String loginName = consultantAddParam.getLoginName();
        String password = consultantAddParam.getPassword();
        String phone = consultantAddParam.getPhone();
        String extMsg = JSONUtil.toJsonStr(consultantAddParam);
        KtsUsers adminUser = createAdminUser(loginName, password, phone, KtsSourceEnum.CONSULTANT, extMsg);
        return adminUser;
    }

    /**
     * 创建咨询师信息
     *
     * @param consultantAddParam
     * @return
     */
    private Integer createUserDataForConsultant(ConsultantAddParam consultantAddParam, Integer userId) {
         final String methodName = "创建咨询师UserData信息";
        KtsUserData ktsUserData = new KtsUserData();
        Integer orgId = consultantAddParam.getOrgId();
        KtsOrgComponent.FeignOrgInfo orgInfo = ktsOrgComponent.getOrgInfoMapById(orgId);
        if (orgInfo == null) {
            String errorDesc = "机构信息未找到";
            RuntimeException exception = new RuntimeException(errorDesc);
            String errorMsg = format("[%s] [异常] [%s] [orgId:%s] [consultantAddParam:%s]", methodName, errorDesc,orgId,JSONUtil.toJsonStr(consultantAddParam));
            log.error(errorMsg, exception);
            throw exception;
        }
        String officeTreePath = orgInfo.getOfficeTreePath();
        Integer officeId = orgInfo.getOfficeId();

        ktsUserData.setUserId(userId);
        ktsUserData.setSource(KtsSourceEnum.CONSULTANT.getName());
        ktsUserData.setRealname(consultantAddParam.getRealName());
        ktsUserData.setSex(consultantAddParam.getGender().byteValue());
        ktsUserData.setBirthday(consultantAddParam.getBirthday());
        ktsUserData.setAvatar(consultantAddParam.getAvatar());
        ktsUserData.setOfficeId(officeId);
        ktsUserData.setOfficeTreePath(officeTreePath);
        ktsUserData.setState(true);
        EntityUtil.setEntityCreateUpdateDate(ktsUserData);
// 填充
        fillRegionInfo(ktsUserData, consultantAddParam);
        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }
    public BaseResponse<Boolean> checkEditDetail(ConsultantUpdateParam ConsultantUpdateParam) {
        //todo: 合法性检查  手机号是否已存在
        return BaseResponse.success(true);
    }


    /**
     * 填充地区信息
     *
     * @param ktsUserData
     * @param param
     */
    private void fillRegionInfo(KtsUserData ktsUserData, ConsultantInfoParam param) {
        List<Integer> regionCodes = param.getRegionCodes();

        String regionTreeName = KtsUserDataUtil.convertRegionListToTrePath(regionCodes);
        ktsUserData.setRegionTreePath(regionTreeName);
        if (CollectionUtils.isEmpty(regionCodes)) {
            return;
        }
        Integer lastCode = regionCodes.get(regionCodes.size()-1);
        ktsUserData.setRegionCode(lastCode);
        ktsRegionComponent.fillRegionName(lastCode,ktsUserData);
    }
    private KtsUsers getUserById(Integer userId) {
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        return ktsUsers;
    }

    /**
     * 检查导入数据的字段
     *
     * @param importParams
     * @return
     */
    private CheckInfo<ConsultantExcelImportParam> checkImportExcelField(List<ConsultantExcelImportParam> importParams) {
        List<ConsultantExcelImportParam> passList = new ArrayList<>(importParams.size());
        List<ImportErrorRecord<ConsultantExcelImportParam>> errorRecordList = new ArrayList<>(100);
        Set<String> phoneRepeatSet = new HashSet<>();
        CheckInfo<ConsultantExcelImportParam> checkInfo = new CheckInfo();
        for (int i = 0; i < importParams.size(); i++) {
            int index = i + 1;
            ConsultantExcelImportParam importParam = importParams.get(i);
            String realName = StringUtils.trim(importParam.getRealName());
            String phone = StringUtils.trim(importParam.getPhone());
            String prefixText = ""; //String.format("第%s行", index);
            StringJoiner errorMsg = new StringJoiner(";", "", ";");
            boolean isWarn = false;
            //学生姓名检查
            if (StringUtils.isEmpty(realName)) {
                isWarn = true;
                errorMsg.add(format("学生姓名不能为空"));
            }

            //手机号检查
            if(StringUtils.isNotBlank(phone)){
                if ( phoneRepeatSet.contains(phone)) {
                    isWarn = true;
                    errorMsg.add(format("excel中手机号重复"));
                } else if (phone.length() != 11) {
                    isWarn = true;
                    errorMsg.add(format("手机号格式不正确"));
                } else {
                    phoneRepeatSet.add(phone);
                }
            }
            if (isWarn) {
                ImportErrorRecord errorRecord = new ImportErrorRecord();
                errorRecord.setTarget(importParam);
                errorRecord.setErrorInfo(errorMsg.toString());
                errorRecordList.add(errorRecord);
            } else {
                passList.add(importParam);
            }
        }

        checkInfo.setErrorRecordList(errorRecordList);
        checkInfo.setValidList(passList);
        return checkInfo;
    }

    private void progressSaveErrorRecordInfo(List<ImportErrorRecord<ConsultantExcelImportParam>> importErrorRecords,
                                             ImportResultData importResultData, Integer userId) {
        //保存错误信息到redis中
        List<String> errorRecordList = importErrorRecords.stream().map(ImportErrorRecord::getErrorInfo).collect(Collectors.toList());
        importResultData.setErrorRecordList(errorRecordList);
        String recordStoreKey = saveErrorRecordInfoToRedis(importErrorRecords, userId);
        importResultData.setDownloadErrorInfoKey(recordStoreKey);
    }
    private String saveErrorRecordInfoToRedis(List<ImportErrorRecord<ConsultantExcelImportParam>> importErrorRecords, Integer userId) {
        String recordJson = JSONUtil.toJsonStr(importErrorRecords);
        String key = format("student-%s-%s-%s", System.currentTimeMillis(), UUID.randomUUID(true).toString(), userId);
        //后面优化到set中
        redisComponent.setKeyStringValue(key, recordJson, 1, TimeUnit.HOURS);
        return key;
    }
    /**
     * 核实待导入数据的有效性
     *
     * @param passList
     * @return
     */
    private CheckInfo<ConsultantExcelImportParam> checkImportExcelData(List<ConsultantExcelImportParam> passList) {

        CheckInfo<ConsultantExcelImportParam> checkInfo = new CheckInfo();
        List<ConsultantExcelImportParam> validList = new ArrayList<>(passList.size());
        List<ImportErrorRecord<ConsultantExcelImportParam>> errorRecordList = new ArrayList<>(100);
        List<String> phoneCollect = passList.stream().map(ConsultantExcelImportParam::getPhone).filter(StringUtils::isNotEmpty).collect(Collectors.toList());

        Set<String> existPhoneSet = new HashSet<>();

        if (CollectionUtils.isNotEmpty(phoneCollect)) {
            List<KtsUsers> usersListForPhone =   ktsUserService.getUsersListByPhone(phoneCollect);
            existPhoneSet = usersListForPhone.stream().map(KtsUsers::getPhone).collect(Collectors.toSet());
        }

        for (int i = 0; i < passList.size(); i++) {
            StringJoiner errorMsg = new StringJoiner(";");
            boolean isWarn = false;
            ConsultantExcelImportParam ConsultantExcelImportParam = passList.get(i);
            String phone = ConsultantExcelImportParam.getPhone();

            //手机号验证  增加手机号为空判断
            if (existPhoneSet.contains(phone)) {
                errorMsg.add(format("手机号[%s]已存在", phone));
                isWarn = true;
            }
            //排除不符合条件的数据
            if (isWarn) {
                ImportErrorRecord errorRecord = new ImportErrorRecord();
                errorRecord.setTarget(ConsultantExcelImportParam);
                errorRecord.setErrorInfo(errorMsg.toString());
                errorRecordList.add(errorRecord);
            } else {
                validList.add(ConsultantExcelImportParam);
            }
        }

        checkInfo.setErrorRecordList(errorRecordList);
        checkInfo.setValidList(validList);
        return checkInfo;
    }
}
