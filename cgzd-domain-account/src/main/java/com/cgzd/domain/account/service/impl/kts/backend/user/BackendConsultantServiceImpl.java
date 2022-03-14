package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.user.TrainingBackgroundDo;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantAddParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchParam;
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
import com.cgzd.domain.account.component.kts.KtsDictionaryComponent;
import com.cgzd.domain.account.component.kts.KtsOrgComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsHasDicts;
import com.cgzd.domain.account.entity.kts.KtsUserCards;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsHasDictsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserCardsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendConsultantService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.EntityUtil;
import com.cgzd.domain.account.util.kts.KtsUserDataUtil;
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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
public class BackendConsultantServiceImpl implements BackendConsultantService {

    @Resource
    private KtsUserDataMapper ktsUserDataMapper;
    @Resource
    private KtsUsersMapper ktsUsersMapper;

    @Resource
    private RedisComponent redisComponent;
    @Resource
    private KtsUserService ktsUserService;
    @Resource
    private KtsUserDataService userDataService;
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
    private LinkedHashMap<String, Function<ImportErrorRecord<ConsultantExcelImportParam>,String>> downloadExcelFieldLinkedMapping = new LinkedHashMap<>();
    private List<String> downloadExcelTitleNameList = new ArrayList<>();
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
    private KtsUserCards getUserCardByUuid(Integer uuid){
        Example example = new Example(KtsUserCards.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("uuid", uuid);
        List<KtsUserCards> ktsUserCards = ktsUserCardsMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsUserCards)) {
            return null;
        }
        KtsUserCards userCards = ktsUserCards.get(0);
        return userCards;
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
        //todo: 业务合法性检查，例如 手机号是否已存在
        Integer userId = createUser(consultantAddParam);
        Integer userDataId = createUserDataForConsultant(consultantAddParam, userId);
        //用户与字典关系
        createHasDicts(consultantAddParam,userDataId);
        //创建咨询师名片
        createUserCards(consultantAddParam,userDataId);
        return BaseResponse.success(true);
    }

    /**
     * 创建咨询关联的字典信息
     * @param consultantAddParam
     * @param userDataId
     */
    private void createHasDicts(ConsultantAddParam consultantAddParam, Integer userDataId) {
        LinkedHashSet<String> skills = consultantAddParam.getSkills();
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
     * @param consultantAddParam
     */
    private void createUserCards(ConsultantAddParam consultantAddParam,Integer userDataId) {
        //机构Id
        Integer orgId = consultantAddParam.getOrgId();
        String orgName = ktsOrgComponent.getOrgName(orgId);
        //教育背景
        String education = consultantAddParam.getEducation();
        // 咨询寄语
        String message = consultantAddParam.getMessage();
        //个人简介
        String summary = consultantAddParam.getSummary();
        //上传的资质图片URL地址
        LinkedHashSet<String> naturals = consultantAddParam.getNaturals();
        //专业职称
        LinkedHashSet<String> professionalTitles = consultantAddParam.getProfessionalTitles();
        //受训背景
        List<ConsultantTrainingBackgroundDto> trainingBackgrounds = consultantAddParam.getTrainingBackgrounds();
        List<TrainingBackgroundDo> trainingBackgroundDoList = convertTrainingBackgroundDto(trainingBackgrounds);
        String professionalTitlesJson = JSONUtil.toJsonStr(professionalTitles);
        //专业技能 对应字典表的code值
        LinkedHashSet<String> skills = consultantAddParam.getSkills();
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
        EntityUtil.setEntityUpdateDate(ktsUserCards);

        int i = ktsUserCardsMapper.insertSelective(ktsUserCards);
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
        ConsultantDetailVo detailVo = new ConsultantDetailVo();
        detailVo.setUuid(uuid);
        detailVo.setRealName(ktsUserData.getNickname());
        detailVo.setGender(ktsUserData.getSex().intValue());
        detailVo.setPhone(ktsUsers.getPhone());
        detailVo.setIdCard(ktsUserData.getIdcard());
        detailVo.setBirthday(ktsUserData.getBirthday());
        detailVo.setAvatar(ktsUserData.getAvatar());
        detailVo.setLoginName(ktsUsers.getUsername());
        KtsUserDataUtil.convertRegionTreePathToList(regionTreePath,detailVo::setRegionCodes);
        //通过userCard获得
        KtsUserCards userCard = getUserCardByUuid(uuid);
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
     * @param ConsultantUpdateParam
     * @return
     */
    @Override
    public BaseResponse<Boolean> editDetail(ConsultantUpdateParam ConsultantUpdateParam) {
        return null;
    }

    /**
     * 搜索
     *
     * @param ConsultantSearchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<ConsultantDetailVo>> query(ConsultantSearchParam ConsultantSearchParam) {
        return null;
    }

    /**
     * 批量导入
     *
     * @param importParams
     * @param backendLoginUserId
     * @return
     */
    @Override
    public BaseResponse<ImportResultData> batchCreateForImportExcel(List<ConsultantExcelImportParam> importParams, Integer backendLoginUserId) {
        return null;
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

    private Integer createUser(ConsultantAddParam ConsultantAddParam) {
        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(ConsultantAddParam.getPhone());
        ktsUsers.setUsername(ConsultantAddParam.getLoginName());
        //todo: admin 加密串，暂时写死 后面了解具体加密算法后更新
        ktsUsers.setPassword("$2y$10$6KdBNAwIKax52mRE4ThTyOxCDA.QKcbrjO/p.dtfNMuKaBsiSOcaS");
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
    private Integer createUserDataForConsultant(ConsultantAddParam ConsultantAddParam, Integer userId) {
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

        // ktsUserData.getNickname() 使用字段默认值'' 即可
        // ktsUserData.setAge(ConsultantAddParam.geta); 使用字段默认值0即可
        // ktsUserData.setStatus(); 使用字段默认值1即可
        // ktsUserData.setIdentity(); 使用字段默认值teacher即可

        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }
    public BaseResponse<Boolean> checkEditDetail(ConsultantUpdateParam ConsultantUpdateParam) {
        //todo: 合法性检查  手机号是否已存在
        return BaseResponse.success(true);
    }


    private void fillRegionInfo(KtsUserData ktsUserData, ConsultantAddParam ConsultantAddParam) {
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
}
