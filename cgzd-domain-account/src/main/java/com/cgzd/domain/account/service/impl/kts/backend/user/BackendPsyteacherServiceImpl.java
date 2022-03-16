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
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherInfoParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.ConsultantDetailVo;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.PsyteacherDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.dictionary.vo.kts.KtsDictsItemVo;
import com.cgzd.domain.account.component.RedisComponent;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsDictionaryComponent;
import com.cgzd.domain.account.component.kts.KtsOrgComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsHasDicts;
import com.cgzd.domain.account.entity.kts.KtsUserCards;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDictsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserCardsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendConsultantService;
import com.cgzd.domain.account.service.kts.backend.user.BackendPsyteacherService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.BCryptUtils;
import com.cgzd.domain.account.util.EntityUtil;
import com.cgzd.domain.account.util.kts.KtsUserDataUtil;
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

/**
 * 咨询师后台管理
 * @author wangnan
 * @create 2022/3/14
 */
@Validated
@Slf4j
@Service
public class BackendPsyteacherServiceImpl implements BackendPsyteacherService {

    @Resource
    private KtsUserDataMapper ktsUserDataMapper;
    @Resource
    private KtsUsersMapper ktsUsersMapper;
    @Resource
    private KtsUserService ktsUserService;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private KtsUserCardsMapper ktsUserCardsMapper;
    @Resource
    private KtsHasDictsMapper ktsHasDictsMapper;
    @Resource
    private KtsDictionaryComponent ktsDictionaryComponent;

    @Resource
    private KtsDeptComponent ktsDeptComponent;
    @Resource
    private KtsBackendUserSearchMapper ktsBackendUserSearchMapper;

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


    /**
     * 添加咨询师
     *
     * @param consultantAddParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> add(PsyteacherAddParam consultantAddParam) {
        //todo: 业务合法性检查，例如 手机号是否已存在
        Integer userId = createUser(consultantAddParam);
        Integer userDataId = createUserDataForConsultant(consultantAddParam, userId);
        //用户与字典关系
        saveHasDicts(consultantAddParam,userDataId);
        //创建咨询师名片
        saveUserCards(consultantAddParam,userDataId);
        return BaseResponse.success(true);
    }

    /**
     * 创建咨询关联的字典信息
     * @param consultantAddParam
     * @param userDataId
     */
    private void saveHasDicts(PsyteacherInfoParam consultantAddParam, Integer userDataId) {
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
    private void saveUserCards(PsyteacherInfoParam consultantInfoParam, Integer userDataId) {
        //机构Id
        Integer orgId = 0;//consultantInfoParam.getOrgId();
        String orgName ="";// ktsOrgComponent.getOrgName(orgId);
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
        ktsUserCards.setSkills(JSONUtil.toJsonStr(skills));
        //专业技能 对应字典表的name
        ktsUserCards.setSkillLabels(JSONUtil.toJsonStr(skillLabels));
        //专业职称
        ktsUserCards.setProfessionalTitle(professionalTitlesJson);
        ktsUserCards.setCustomProfessionalTitle(professionalTitlesJson);
        //上传的资质图片URL地址
        ktsUserCards.setNatural(JSONUtil.toJsonStr(naturals));
        //todo: 待了解计算公式在做调整
        ktsUserCards.setCompleteRate(100);
        ktsUserCards.setViewNum(0);
        //受训背景
        ktsUserCards.setTrain(JSONUtil.toJsonStr(trainingBackgroundDoList));

        Example where = new Example(KtsUserCards.class);
        Example.Criteria criteria = where.createCriteria();
        criteria.andEqualTo("uuid",userDataId);
        PageHelper.startPage(1, 1);
        List<KtsUserCards> searchList = ktsUserCardsMapper.selectByExample(where);
        EntityUtil.setEntityUpdateDate(ktsUserCards);
        if (CollectionUtils.isEmpty(searchList)) {
            EntityUtil.setEntityCreateUpdateDate(ktsUserCards);
            int i = ktsUserCardsMapper.insertSelective(ktsUserCards);
        }else{
            int i = ktsUserCardsMapper.updateByExampleSelective(ktsUserCards, where);
        }


    }

    /**
     * 获得详情
     *
     * @param consultantUuid
     */
    @Override
    public BaseResponse<PsyteacherDetailVo> getDetail(Integer consultantUuid) {
        final String methodName = "根据咨询师的uuid查询详情";
        log.info("[{}] [请求参数] [consultantUuid:{}]", methodName, consultantUuid);
        KtsUserData ktsUserData = userDataService.getUserDataByUuid(consultantUuid);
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
        PsyteacherDetailVo detailVo = new PsyteacherDetailVo();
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
            String professionalTitle = userCard.getProfessionalTitle();
            List<String> professionalTitles = JSONUtil.toList(professionalTitle, String.class);
            String skills = userCard.getSkills();
            List<String>  skillCodes=JSONUtil.toList(skills, String.class);
            String natural = userCard.getNatural();
            List<String> naturals =JSONUtil.toList(natural, String.class);
            String train = userCard.getTrain();
            List<TrainingBackgroundDo> trainingBackgroundsDos=JSONUtil.toList(train, TrainingBackgroundDo.class);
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
     * @param consultantupdateparam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> editDetail(PsyteacherUpdateParam consultantupdateparam) {
         final String methodName = "编辑咨询师信息";
        Integer uuid = consultantupdateparam.getUuid();
        KtsUserData userData = userDataService.getUserDataByUuid(uuid);
        Integer userId = userData.getUserId();
        String loginName = consultantupdateparam.getLoginName();
        BaseResponse<Boolean> baseResponse = ktsUserService.updateUserNameByUserId(userId, loginName);
        if (!Boolean.TRUE.equals(baseResponse.getData())) {
               log.warn("[{}] [结束] [baseResponse:{}] [ConsultantUpdateParam:{}]", methodName,JSONUtil.toJsonStr(baseResponse),JSONUtil.toJsonStr(consultantupdateparam));
            return baseResponse;
        }
        updateUserData(uuid, consultantupdateparam.getRealName());
        saveUserCards(consultantupdateparam,uuid);
        saveHasDicts(consultantupdateparam,uuid);
        return BaseResponse.success(true);
    }

    private void updateUserData(Integer uuid,String realname){
        KtsUserData updateData = new KtsUserData();
        EntityUtil.setEntityUpdateDate(updateData);
        updateData.setUuid(uuid);
        updateData.setRealname(realname);
        int i = ktsUserDataMapper.updateByPrimaryKeySelective(updateData);
    }

    /**
     * 搜索
     *
     * @param consultantSearchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<PsyteacherSearchResultDto>> query(PsyteacherSearchParam consultantSearchParam) {
        consultantSearchParam.setSource(KtsSourceEnum.PSY_TEACHER.getName());
        Integer classes = consultantSearchParam.getClasses();

        Page<ConsultantSearchResultDto> page = PageHelper.startPage(consultantSearchParam.getPageNum(), consultantSearchParam.getPageSize(), "uuid desc");
        List<PsyteacherSearchResultDto> searchResult =  new ArrayList<>();;
        // 班级id 不为空,
        if (Objects.nonNull(classes)) {
            searchResult = ktsBackendUserSearchMapper.searchPsyteacherUserDataWithUsersAndHasDepts(consultantSearchParam);
        } else {
            searchResult = ktsBackendUserSearchMapper.searchPsyteacherUserDataWithUsers(consultantSearchParam);
        }
        if (CollectionUtils.isNotEmpty(searchResult)) {
            ktsDeptComponent.fillPersonalSchoolAboutName(searchResult);
        }
     //  setFillSearchInfo(searchResult);
        PageResult<PsyteacherSearchResultDto> pageResult = new PageResult<>();
        pageResult.setTotal(page.getTotal());
        pageResult.setList(searchResult);
        return BaseResponse.success(pageResult);
    }

    private void setFillSearchInfo(List<PsyteacherSearchResultDto> searchResult) {
        if (CollectionUtils.isEmpty(searchResult)) {
            return;
        }
        Map<Integer, PsyteacherSearchResultDto> map = searchResult.stream().collect(Collectors.toMap(PsyteacherSearchResultDto::getUuid, Function.identity(), (o, n) -> n));
        List<KtsUserCards> userCardList = getUserCardListByUuid(map.keySet());
        userCardList.forEach(userCard -> {
            Integer uuid = userCard.getUuid();
            String orgName = userCard.getOrgName();
            String skillLabels = userCard.getSkillLabels();
            if (StringUtils.isBlank(skillLabels)) {
                skillLabels = "[]";
            }
            List<String> skillNames = JSONUtil.toList(skillLabels, String.class);
            PsyteacherSearchResultDto searchResultDto = map.get(uuid);
            if (searchResultDto == null) {
                return;
            }

        });
    }

    private Integer createUser(PsyteacherAddParam ConsultantAddParam) {
        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(ConsultantAddParam.getPhone());
        ktsUsers.setUsername(ConsultantAddParam.getLoginName());
        String password = ConsultantAddParam.getPassword();
        String hashpw = BCryptUtils.hashpw(password);
        ktsUsers.setPassword(hashpw);
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        Integer id = ktsUsers.getId();
        return id;
    }

    /**
     * 创建学生用户信息
     *
     * @param ConsultantAddParam
     * @return
     */
    private Integer createUserDataForConsultant(PsyteacherAddParam ConsultantAddParam, Integer userId) {
        KtsUserData ktsUserData = new KtsUserData();
        ktsUserData.setUserId(userId);
        ktsUserData.setSource(KtsSourceEnum.CONSULTANT.getName());

        ktsUserData.setRealname(ConsultantAddParam.getRealName());
        ktsUserData.setSex(ConsultantAddParam.getGender().byteValue());
        ktsUserData.setBirthday(ConsultantAddParam.getBirthday());
        ktsUserData.setAvatar(ConsultantAddParam.getAvatar());

        ktsUserData.setState(true);
        EntityUtil.setEntityCreateUpdateDate(ktsUserData);
// 填充
        fillRegionInfo(ktsUserData, ConsultantAddParam);

        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }

    public BaseResponse<Boolean> checkEditDetail(ConsultantUpdateParam ConsultantUpdateParam) {
        //todo: 合法性检查  手机号是否已存在
        return BaseResponse.success(true);
    }

    private void fillRegionInfo(KtsUserData ktsUserData, PsyteacherAddParam ConsultantAddParam) {
        List<Integer> regionCodes = ConsultantAddParam.getRegionCodes();
        if (CollectionUtils.isEmpty(regionCodes)) {
            return;
        }
        String regionTreeName = StringUtils.join(regionCodes, ",");
        Integer firstCode = regionCodes.get(0);
        ktsUserData.setRegionCode(firstCode);
        ktsUserData.setRegionTreePath(regionTreeName);
        //todo: 依赖字典服务 根据code获得信息即可，取数据的tree_name字段
        ktsUserData.setRegionTreeName("北京市|市辖区|东城区");
    }
    private KtsUsers getUserById(Integer userId) {
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        return ktsUsers;
    }
}
