package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.account.dto.kts.backend.user.TrainingBackgroundDo;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherInfoParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherTrainingBackgroundDto;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.PsyteacherDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.dictionary.vo.kts.KtsDictsItemVo;
import com.cgzd.domain.account.component.TransactionCommitHandlerComponent;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsDictionaryComponent;
import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
import com.cgzd.domain.account.component.kts.KtsRoleComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsHasDepts;
import com.cgzd.domain.account.entity.kts.KtsHasDicts;
import com.cgzd.domain.account.entity.kts.KtsUserCards;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserEdu;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDeptsMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDictsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserCardsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserEduMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendPsyteacherService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.BCryptUtils;
import com.cgzd.domain.account.util.EntityUtil;
import com.cgzd.domain.account.util.kts.KtsUserDataUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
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
public class BackendPsyteacherServiceImpl extends BackendUserSupport implements BackendPsyteacherService {


    @Resource
    private KtsUserCardsMapper ktsUserCardsMapper;
    @Resource
    private KtsHasDictsMapper ktsHasDictsMapper;
    @Resource
    private KtsDictionaryComponent ktsDictionaryComponent;
    @Resource
    private KtsUserEduMapper ktsUserEduMapper;
    @Resource
    private KtsDeptComponent ktsDeptComponent;
    @Resource
    private KtsBackendUserSearchMapper ktsBackendUserSearchMapper;
    @Resource
    private KtsHasDeptsMapper ktsHasDeptsMapper;
    @Resource
    private KtsRegionComponent ktsRegionComponent;
    @Resource
    private KtsRoleComponent ktsRoleComponent;
    @Resource
    private TransactionCommitHandlerComponent transactionHandlerComponent;
//    @Resource
//    private KtsOfficeComponent ktsOfficeComponent;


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
     * 添加心理老师
     *
     * @param psyteacherAddParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> add(PsyteacherAddParam psyteacherAddParam) {
         final String methodName = "添加心理老师";
        SchoolDto officeGradeClass = psyteacherAddParam.getOfficeGradeClass();
        String phone = psyteacherAddParam.getPhone();
        //手机号存返回所属user对象
//        KtsUsers ktsUsers = createUserForUserData(phone,true);
//        Integer userId =ktsUsers.getId();
        //创建管理员账号
        KtsUsers adminUser = createAdminUser(psyteacherAddParam);
        Integer userId = adminUser.getId();
        String idCard = psyteacherAddParam.getIdCard();
        boolean idCardRepeat =  isIdCardRepeat(null,idCard);
        //身份证号是否存在
        if (idCardRepeat) {
            String warnMsg = format("%s,身份证号重复",psyteacherAddParam.getIdCard());
            log.warn("[{}] [结束] [{}] [psyteacherAddParam:{}]", methodName,warnMsg,JSONUtil.toJsonStr(psyteacherAddParam));
            return BaseResponse.errorWithData(CodeConsEnum.Fail_CODE.getCode(), false,warnMsg);
        }
        Integer userDataId = createUserDataForPsyteacher(psyteacherAddParam, userId);
        //用户与字典关系
        saveHasDicts(psyteacherAddParam,userDataId);
        //创建咨询师名片
        saveUserCards(psyteacherAddParam,userDataId);

        String trackInfo =methodName.concat(format("-userId:%s",userId));
        createHshDepts(userDataId,officeGradeClass);
        //只有在事务成功提交后执行
        transactionHandlerComponent.handle(() -> {
            BaseResponse baseResponse = ktsRoleComponent.grantUserPsyteacherRole(userId);
            log.info("[{}] [添加心理老师角色] [baseResponse:{}] [userId:{}] [userDataId:{}]", methodName, JSONUtil.toJsonStr(baseResponse), userId,userDataId);
        }, trackInfo);
        return BaseResponse.success(true);
    }
    private void createHshDepts(Integer userDataId, SchoolDto schoolDto) {
        Integer classes = schoolDto.getClasses();
        Integer grades = schoolDto.getGrades();
        List<Integer> deptIds = Lists.newArrayList(classes, grades);
        for (Integer deptId : deptIds) {
            KtsHasDepts ktsHasDepts = new KtsHasDepts();
            ktsHasDepts.setDeptId(deptId);
            ktsHasDepts.setModelType(KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
            ktsHasDepts.setModelId(userDataId.longValue());
            int i = ktsHasDeptsMapper.insertSelective(ktsHasDepts);
        }
    }
    private void updateHasDepts(PsyteacherUpdateParam psyteacherUpdateParam) {
        Integer uuid = psyteacherUpdateParam.getUuid();
        SchoolDto officeGradeClass = psyteacherUpdateParam.getOfficeGradeClass();
        Integer grades = officeGradeClass.getGrades();
        Integer classes = officeGradeClass.getClasses();
        List<Integer> deptIdList = Lists.newArrayList(grades, classes);

        Example example = new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("modelId", uuid)
                .andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        PageHelper.startPage(1, 2);
        ktsHasDeptsMapper.deleteByExample(example);

        createHshDepts(uuid, officeGradeClass);

    }
    /**
     * 创建咨询关联的字典信息
     * @param psyteacherInfoParam
     * @param userDataId
     */
    private void saveHasDicts(PsyteacherInfoParam psyteacherInfoParam, Integer userDataId) {
         final String methodName = "保存心理老师与关联字典信息的关系";
        LinkedHashSet<String> skills = psyteacherInfoParam.getSkills();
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

    private List<TrainingBackgroundDo> convertTrainingBackgroundDto( List<PsyteacherTrainingBackgroundDto> dtos){
        if (CollectionUtils.isEmpty(dtos)) {
            return new ArrayList<>();
        }
        List<TrainingBackgroundDo> dos = new ArrayList<>(dtos.size());
        for (PsyteacherTrainingBackgroundDto dto : dtos) {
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
     * @param psyteacherInfoParam
     */
    private void saveUserCards(PsyteacherInfoParam psyteacherInfoParam, Integer userDataId) {
        //机构Id
        Integer orgId = 0;//consultantInfoParam.getOrgId();
        String orgName ="";// ktsOrgComponent.getOrgName(orgId);
        //教育背景
        String education = psyteacherInfoParam.getEducation();
        // 咨询寄语
        String message = psyteacherInfoParam.getMessage();
        //个人简介
        String summary = psyteacherInfoParam.getSummary();
        //上传的资质图片URL地址
        LinkedHashSet<String> naturals = psyteacherInfoParam.getNaturals();
        //专业职称
        LinkedHashSet<String> professionalTitles = psyteacherInfoParam.getProfessionalTitles();
        //受训背景
        List<PsyteacherTrainingBackgroundDto> trainingBackgrounds = psyteacherInfoParam.getTrainingBackgrounds();
        List<TrainingBackgroundDo> trainingBackgroundDoList = convertTrainingBackgroundDto(trainingBackgrounds);
        String professionalTitlesJson = JSONUtil.toJsonStr(professionalTitles);
        //专业技能 对应字典表的code值
        LinkedHashSet<String> skills = psyteacherInfoParam.getSkills();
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
        final String methodName = "根据心理老师的uuid查询详情";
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
            List<PsyteacherTrainingBackgroundDto> trainingBackgrounds =trainingBackgroundsDos.stream().map(item->{
                PsyteacherTrainingBackgroundDto dto = new PsyteacherTrainingBackgroundDto();
                dto.setStartDate(item.getStart_at());
                dto.setEndDate(item.getEnd_at());
                dto.setOrgName(item.getOrgname());
                dto.setTitleName(item.getTitle());
                return dto;
            }).collect(Collectors.toList());
//            detailVo.setOrgId(userCard.getOrgId());
            detailVo.setProfessionalTitles(professionalTitles);
            detailVo.setSkillCodes(skillCodes);
            detailVo.setMessage(userCard.getMessage());
            detailVo.setSummary(userCard.getSummary());
            detailVo.setNaturals(naturals);
            detailVo.setEducation(userCard.getEducation());
            detailVo.setTrainingBackgrounds(trainingBackgrounds);
            createSchoolDto(ktsUserData.getOfficeId(),detailVo);
        }
        // 学校、年级、班级
        return BaseResponse.success(detailVo);
    }

    private void createSchoolDto(Integer officeId,PsyteacherDetailVo detailVo){
        Integer uuid = detailVo.getUuid();
        SchoolDto schoolDto = new SchoolDto();
        schoolDto.setSchools(officeId);
        Example example = new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("modelId", uuid)
                .andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        PageHelper.startPage(1, 2);
        List<KtsHasDepts> ktsHasDepts = ktsHasDeptsMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(ktsHasDepts)) {
            List<Integer> depIdList = ktsHasDepts.stream().map(KtsHasDepts::getDeptId).collect(Collectors.toList());
            List<DeptInfoDto> deptInfoByIds = ktsDeptComponent.getDeptInfoByIds(depIdList);
            if (CollectionUtils.isNotEmpty(deptInfoByIds)) {
                Map<String, DeptInfoDto> deptMap = deptInfoByIds.stream().collect(Collectors.toMap(DeptInfoDto::getType, Function.identity(), (o, n) -> o));
                DeptInfoDto deptClass = deptMap.get(KtsDeptComponent.TYPE_CLASS);
                DeptInfoDto deptGrade = deptMap.get(KtsDeptComponent.TYPE_GRADE);
                if (deptClass != null) {
                    schoolDto.setClasses(deptClass.getId());
                }
                if (deptGrade != null) {
                    schoolDto.setGrades(deptGrade.getId());
                }
            }
        }
        detailVo.setOfficeGradeClass(schoolDto);
    }
    /**
     * 编辑
     *
     * @param psyteacherUpdateParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> editDetail(PsyteacherUpdateParam psyteacherUpdateParam) {
         final String methodName = "编辑心理老师信息";
        Integer uuid = psyteacherUpdateParam.getUuid();
        KtsUserData userData = userDataService.getUserDataByUserIdWithSource(uuid);
        Integer userId = userData.getUserId();
        String loginName = psyteacherUpdateParam.getLoginName();
        String phone = psyteacherUpdateParam.getPhone();
        //更新登录名
        BaseResponse<Boolean> baseResponse = ktsUserService.updateUserNameByUserId(userId, loginName);
        if (!Boolean.TRUE.equals(baseResponse.getData())) {
               log.warn("[{}] [结束] [baseResponse:{}] [ConsultantUpdateParam:{}]", methodName,JSONUtil.toJsonStr(baseResponse),JSONUtil.toJsonStr(psyteacherUpdateParam));
            return baseResponse;
        }
        String idCard = psyteacherUpdateParam.getIdCard();
        boolean idCardRepeat =  isIdCardRepeat(uuid,idCard);
        //判断证件号是否存在
        if (idCardRepeat) {
            String warnMsg = format("%s,证件号重复",psyteacherUpdateParam.getIdCard());
            log.warn("[{}] [结束] [{}] [psyteacherUpdateParam:{}]", methodName,warnMsg,JSONUtil.toJsonStr(psyteacherUpdateParam));
            return BaseResponse.errorWithData(CodeConsEnum.Fail_CODE.getCode(), false,warnMsg);
        }

        KtsUsers ktsUsers = ktsUserService.getUsersByPhone(phone);
        //判断手机号是否存在
        if (!ktsUsers.getId().equals(userId)) {
            String warnMsg = format("%s,手机号已存在",phone);
            log.warn("[{}] [结束] [{}] [psyteacherUpdateParam:{}]",
                    methodName,warnMsg,JSONUtil.toJsonStr(psyteacherUpdateParam));
            return BaseResponse.errorWithData(CodeConsEnum.Fail_CODE.getCode(), false,warnMsg);
        }
        updateUserData(uuid, psyteacherUpdateParam);
        saveUserCards(psyteacherUpdateParam,uuid);
        saveHasDicts(psyteacherUpdateParam,uuid);
        updateHasDepts(psyteacherUpdateParam);
        return BaseResponse.success(true);
    }

    private void updateUserData(Integer uuid,PsyteacherUpdateParam psyteacherUpdateParam){
         final String methodName = "更新心理老师UserData信息";
        SchoolDto officeGradeClass = psyteacherUpdateParam.getOfficeGradeClass();
        Integer schools = officeGradeClass.getSchools();
        OfficeInfoDto officeInfoDto = ktsOfficeComponent.getOfficeInfoById(schools);
        if (officeInfoDto == null) {
            String errorDesc = "学校信息未找到";
            RuntimeException exception = new RuntimeException(errorDesc);
            String errorMsg = format("[%s] [异常] [%s] [schools:%s] [psyteacherUpdateParam:%s]", methodName, errorDesc, schools, JSONUtil.toJsonStr(psyteacherUpdateParam));
            log.error(errorMsg, exception);
            throw exception;
        }
        String officeTreePath = officeInfoDto.getTreePath();
        KtsUserData updateData = new KtsUserData();
        EntityUtil.setEntityUpdateDate(updateData);
        String realName = psyteacherUpdateParam.getRealName();
        updateData.setUuid(uuid);
        updateData.setRealname(realName);
        updateData.setOfficeId(schools);
        updateData.setOfficeTreePath(officeTreePath);
        updateData.setAvatar(psyteacherUpdateParam.getAvatar());
        updateData.setSex(psyteacherUpdateParam.getGender().byteValue());
        updateData.setBirthday(psyteacherUpdateParam.getBirthday());
        updateData.setIdcard(psyteacherUpdateParam.getIdCard());
        int i = ktsUserDataMapper.updateByPrimaryKeySelective(updateData);
    }

    /**
     * 搜索
     *
     * @param psyteacherSearchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<PsyteacherSearchResultDto>> query(PsyteacherSearchParam psyteacherSearchParam) {
        psyteacherSearchParam.setSource(KtsSourceEnum.PSY_TEACHER.getName());
        Integer classes = psyteacherSearchParam.getClasses();
        psyteacherSearchParam.genRegionTreePath();
        Page<PsyteacherSearchResultDto> page = PageHelper.startPage(psyteacherSearchParam.getPageNum(), psyteacherSearchParam.getPageSize(), "uuid desc");
        List<PsyteacherSearchResultDto> searchResult =  new ArrayList<>();;
        // 班级id 不为空,
        if (Objects.nonNull(classes)) {
            searchResult = ktsBackendUserSearchMapper.searchPsyteacherUserDataWithUsersAndHasDepts(psyteacherSearchParam);
        } else {
            searchResult = ktsBackendUserSearchMapper.searchPsyteacherUserDataWithUsers(psyteacherSearchParam);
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

    private KtsUsers createAdminUser(PsyteacherAddParam psyteacherAddParam) {
        String loginName = psyteacherAddParam.getLoginName();
        String password = psyteacherAddParam.getPassword();
        String phone = psyteacherAddParam.getPhone();
        String extMsg = JSONUtil.toJsonStr(psyteacherAddParam);
        KtsUsers adminUser = createAdminUser(loginName, password, phone, KtsSourceEnum.PSY_TEACHER, extMsg);
        return adminUser;
    }

    /**
     * 创建心理老师信息
     *
     * @param psyteacherAddParam
     * @return
     */
    private Integer createUserDataForPsyteacher(PsyteacherAddParam psyteacherAddParam, Integer userId) {
         final String methodName = "创建心理老师UserData信息";
        KtsUserData ktsUserData = new KtsUserData();
        SchoolDto officeGradeClass = psyteacherAddParam.getOfficeGradeClass();
        Integer schools = officeGradeClass.getSchools();
        OfficeInfoDto officeInfoDto = ktsOfficeComponent.getOfficeInfoById(schools);
        if (officeInfoDto == null) {
            String errorDesc = "学校信息未找到";
            RuntimeException exception = new RuntimeException(errorDesc);
            String errorMsg = format("[%s] [异常] [%s] [schools:%s] [psyteacherAddParam:%s]", methodName, errorDesc, schools, JSONUtil.toJsonStr(psyteacherAddParam));
            log.error(errorMsg, exception);
            throw exception;
        }
        String officeTreePath = officeInfoDto.getTreePath();
        ktsUserData.setUserId(userId);
        ktsUserData.setSource(KtsSourceEnum.PSY_TEACHER.getName());

        ktsUserData.setRealname(psyteacherAddParam.getRealName());
        ktsUserData.setSex(psyteacherAddParam.getGender().byteValue());
        ktsUserData.setBirthday(psyteacherAddParam.getBirthday());
        ktsUserData.setAvatar(psyteacherAddParam.getAvatar());
        ktsUserData.setOfficeId(schools);
        ktsUserData.setIdcard(psyteacherAddParam.getIdCard());
        ktsUserData.setOfficeTreePath(officeTreePath);
        ktsUserData.setState(true);
        EntityUtil.setEntityCreateUpdateDate(ktsUserData);
// 填充
        fillRegionInfo(ktsUserData, psyteacherAddParam);

        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }

    public BaseResponse<Boolean> checkEditDetail(PsyteacherUpdateParam psyteacherUpdateParam) {
        //todo: 合法性检查  手机号是否已存在
        return BaseResponse.success(true);
    }


    private void fillRegionInfo(KtsUserData ktsUserData, PsyteacherAddParam studentAddParam) {
        List<Integer> regionCodes = studentAddParam.getRegionCodes();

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
    // 获得学生与学校班级关系
    private KtsUserEdu getUserEduByUuid(Integer uuid) {
        Example example = new Example(KtsUserEdu.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("uuid", uuid);
        PageHelper.startPage(1, 1);
        List<KtsUserEdu> searchResult = ktsUserEduMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUserEdu ktsUserEdu = searchResult.get(0);
        return ktsUserEdu;
    }
}
