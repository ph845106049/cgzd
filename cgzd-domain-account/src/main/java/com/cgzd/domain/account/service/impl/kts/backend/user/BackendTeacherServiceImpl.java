package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.Enum.dictionary.GenderTypeEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherBaseParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.util.kts.TeacherUtil;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.KtsUserDataBaseInfoVo;
import com.cgzd.common.account.vo.kts.userdata.TeacherDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.RedisComponent;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsHasDepts;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserEdu;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDeptsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserEduMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendTeacherService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.DateUtil;
import com.cgzd.domain.account.util.EntityUtil;
import com.cgzd.domain.account.util.GenderUtil;
import com.cgzd.domain.account.util.excel.ExcelData;
import com.cgzd.domain.account.util.excel.ExportExcelUtils;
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

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * 老师管理
 * @author dlkang
 * @create 2022/3/2 18:33
 * @description
 */
@Validated
@Service
public class BackendTeacherServiceImpl  extends BackendUserSupport implements BackendTeacherService {

    @Resource
    private KtsHasDeptsMapper ktsHasDeptsMapper;

    @Resource
    private KtsBackendUserSearchMapper ktsBackendUserSearchMapper;

    @Resource
    private KtsDeptComponent ktsDeptComponent;
    @Resource
    private RedisComponent redisComponent;

    @Resource
    private KtsRegionComponent ktsRegionComponent;
    @Resource @Lazy
    private BackendTeacherService self;
    private LinkedHashMap<String, Function<ImportErrorRecord<TeacherExcelImportParam>,String>> downloadExcelFieldLinkedMapping = new LinkedHashMap<>();

    private  final Map<String, String> identityMap = new LinkedHashMap<>();
    private List<String> downloadExcelTitleNameList = new ArrayList<>();
    private final String EXCEL_DOWNLOAD_TITLE_TEACHER_NAME = "姓名";
    private final String EXCEL_DOWNLOAD_TITLE_GENDER = "性别";
    private final String EXCEL_DOWNLOAD_TITLE_PHONE = "手机号";
    private final String EXCEL_DOWNLOAD_TITLE_ID_CARD = "身份证号";
    private final String EXCEL_DOWNLOAD_TITLE_BIRTHDAY = "出生日期";
    private final String EXCEL_DOWNLOAD_TITLE_IDENTITY = "身份";
    private final String EXCEL_DOWNLOAD_TITLE_ERROR_INFO = "错误信息";

    @PostConstruct
    public void init(){
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_TEACHER_NAME,(t)->t.getTarget().getRealName());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_GENDER,(t)->t.getTarget().getGender());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_PHONE,(t)->t.getTarget().getPhone());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_ID_CARD,(t)->t.getTarget().getIdCard());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_BIRTHDAY,(t)->t.getTarget().getBirthday());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_IDENTITY,(t)->t.getTarget().getIdentity());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_ERROR_INFO,(t)->t.getErrorInfo());
        downloadExcelTitleNameList = downloadExcelFieldLinkedMapping.keySet().stream().collect(Collectors.toList());

        identityMap.put("老师",KtsSourceEnum.TEACHER.getName());
        identityMap.put("校长",KtsSourceEnum.PRINCIPAL.getName());
    }

    @Data
    private static class ImportErrorRecord<E> {
        private E target;
        private String errorInfo;
    }

    @Data
    private static class CheckInfo<E> {
        private List<ImportErrorRecord<E>> errorRecordList = new ArrayList<>();
        private List<TeacherExcelImportParam> validList;
        private boolean isFail;
        private String failMsg;

        public boolean isContainErrorRecord() {
            return CollectionUtils.isNotEmpty(errorRecordList);
        }
    }
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> add(TeacherAddParam teacherAddParam) {
         final String methodName = "添加老师";
           log.info("[{}] [请求参数] [teacherAddParam:{}]", methodName,JSONUtil.toJsonStr(teacherAddParam));
        SchoolDto officeGradeClass = teacherAddParam.getOfficeGradeClass();
        KtsUsers ktsUsers = createUserForUserData(teacherAddParam.getPhone(),true);
        Integer userId = ktsUsers.getId();
        String idCard = teacherAddParam.getIdCard();
        boolean idCardRepeat =  isIdCardRepeat(null,idCard);
        //身份证号是否存在
        if (idCardRepeat) {
            String warnMsg = format("%s,身份证号重复",teacherAddParam.getIdCard());
            log.warn("[{}] [结束] [{}] [teacherAddParam:{}]", methodName,warnMsg,JSONUtil.toJsonStr(teacherAddParam));
            return BaseResponse.errorWithData(CodeConsEnum.Fail_CODE.getCode(), false,warnMsg);
        }
        Integer userDataId = createUserDataForStudent(teacherAddParam, userId);
        // 添加学生与学校班级关系
        saveUserDataEdu(userDataId, userId, officeGradeClass);

        createHshDepts(userDataId, officeGradeClass);
        return BaseResponse.success(true);
    }

    /**
     * 获得详情
     *
     * @param uuid
     */
    @Override
    public BaseResponse<TeacherDetailVo> getDetail(Integer uuid) {
        // userData  头像、姓名、地区、生日、学号、身份证 性别
        // kts_users:手机号
        // kts_user_edu 获得学校、年级、班级信息
        KtsUserData ktsUserData = getUserDataByUuid(uuid);
        if (ktsUserData == null) {
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), "未找到用户信息");
        }
        Integer userId = ktsUserData.getUserId();
        KtsUsers ktsUsers = getUserById(userId);
        KtsUserEdu ktsUserEdu = getUserEduByUuid(uuid);
        TeacherDetailVo studentDetailVo = genTeacherDetailVo(ktsUsers, ktsUserData, ktsUserEdu);
        return BaseResponse.success(studentDetailVo);
    }

    /**
     * 编辑
     *
     * @param teacherUpdateParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> editDetail(TeacherUpdateParam teacherUpdateParam) {
         final String methodName = "更新老师信息";
        log.info("[{}] [请求参数] [teacherUpdateParam:{}]", methodName,JSONUtil.toJsonStr(teacherUpdateParam));
        String phone = teacherUpdateParam.getPhone();
        Integer uuid = teacherUpdateParam.getUuid();
        SchoolDto officeGradeClass = teacherUpdateParam.getOfficeGradeClass();

        KtsUsers ktsUsers = ktsUserService.getUsersByPhone(phone);
        KtsUserDataBaseInfoVo userDataBaseInfo  = userDataService.getUserDataBaseInfoByUuids(uuid);
        Integer userIdOfUserData = userDataBaseInfo.getUserId();
        //手机号是否存在
        if (!ktsUsers.getId().equals(userIdOfUserData)) {
            String warnMsg = format("%s,手机号已存在",phone);
            log.warn("[{}] [结束] [{}] [teacherUpdateParam:{}]",
                    methodName,warnMsg,JSONUtil.toJsonStr(teacherUpdateParam));
            return BaseResponse.errorWithData(CodeConsEnum.Fail_CODE.getCode(), false,warnMsg);
        }

        String idCard = teacherUpdateParam.getIdCard();
        boolean idCardRepeat =  isIdCardRepeat(uuid,idCard);
        //判断证件号是否存在
        if (idCardRepeat) {
            String warnMsg = format("%s,身份证号重复",teacherUpdateParam.getIdCard());
            log.warn("[{}] [结束] [{}] [teacherUpdateParam:{}]", methodName,warnMsg,JSONUtil.toJsonStr(teacherUpdateParam));
            return BaseResponse.errorWithData(CodeConsEnum.Fail_CODE.getCode(), false,warnMsg);
        }



        // userData  头像、姓名、地区、生日、学号、身份证 性别
        updateUserData(teacherUpdateParam);
        // kts_users:手机号
        updateUser(teacherUpdateParam);


        // kts_user_edu 获得学校、年级、班级信息， 用uuid 更新 只有一条
        saveUserDataEdu(uuid,userIdOfUserData,officeGradeClass);
        // 学生与年级和班级关系
        updateHasDepts(teacherUpdateParam);
        return BaseResponse.success(true);
    }

    /**
     * 搜索
     *
     * @param teacherSearchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<TeacherDetailVo>> query(TeacherSearchParam teacherSearchParam) {
        Integer classes = teacherSearchParam.getClasses();
        Integer pageNum = teacherSearchParam.getPageNum();
        Integer pageSize = teacherSearchParam.getPageSize();
        teacherSearchParam.genRegionTreePath();
        teacherSearchParam.setSources(TeacherUtil.getIdentityRange());
        Page<TeacherSearchResultDto> page = PageHelper.startPage(pageNum, pageSize,"uuid desc");
        List<TeacherSearchResultDto> searchDataList = new ArrayList<>();

        // 班级id 不为空,
        if (Objects.nonNull(classes)) {
            searchDataList = ktsBackendUserSearchMapper.searchTeacherUserDataWithUsersAndHasDepts(teacherSearchParam);
        } else {
            searchDataList = ktsBackendUserSearchMapper.searchTeacherUserDataWithUsers(teacherSearchParam);
        }
        if (CollectionUtils.isNotEmpty(searchDataList)) {
            ktsDeptComponent.fillPersonalSchoolAboutName(searchDataList);
        }

        PageResult pageResult = new PageResult();
        pageResult.setList(searchDataList);
        pageResult.setTotal(page.getTotal());

        return BaseResponse.success(pageResult);
    }

    /**
     * 批量导入
     *
     * @param importParams
     * @param backendLoginUserId
     * @return
     */
    @Override
    public BaseResponse<ImportResultData> batchCreateForImportExcel(List<TeacherExcelImportParam> importParams, Integer backendLoginUserId) {
         final String methodName = "批量导入老师";
        ImportResultData importResultData = new ImportResultData();
        KtsUsers ktsUsers = getUserById(backendLoginUserId.intValue());
//        Integer officeId = ktsUsers.getOfficeId();
//        if (officeId == null || officeId < 1) {
//            String warnMsg = "当前用户未绑定学校信息";
//            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
//        }

        if (CollectionUtils.isEmpty(importParams)) {
            String warnMsg = "参数数据为空";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        TeacherExcelImportParam importParam = importParams.get(0);
        SchoolDto schoolDto = importParam.getOfficeGradeClass();
        Integer schools = schoolDto.getSchools();
        //检查字段
        CheckInfo<TeacherExcelImportParam> filedCheckInfo = checkImportExcelField(importParams);
        List<ImportErrorRecord<TeacherExcelImportParam>> importFieldErrorRecords = filedCheckInfo.getErrorRecordList();
        if (filedCheckInfo.isFail()) {
            String failMsg = filedCheckInfo.getFailMsg();
            progressSaveErrorRecordInfo(filedCheckInfo.getErrorRecordList(), importResultData, backendLoginUserId);
          //  return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), failMsg);
            return BaseResponse.success(importResultData);
        }
        //处理数据
        List<TeacherExcelImportParam> passList = filedCheckInfo.getValidList();
        //全都没有通过字段信息检查
        if (CollectionUtils.isEmpty(passList)) {
            progressSaveErrorRecordInfo(filedCheckInfo.getErrorRecordList(), importResultData, backendLoginUserId);
            return BaseResponse.success(importResultData);
        }
        //验证待导入的数据有效性
        CheckInfo<TeacherExcelImportParam> dataCheckInfo = checkImportExcelData(passList, schools);
        List<TeacherExcelImportParam> validList = dataCheckInfo.getValidList();
        List<ImportErrorRecord<TeacherExcelImportParam>> importDataErrorRecords = dataCheckInfo.getErrorRecordList();
        for (int i = 0; i < validList.size(); i++) {
            TeacherExcelImportParam teacherExcelImportParam = validList.get(i);
            SchoolDto officeGradeClass = teacherExcelImportParam.getOfficeGradeClass();
            TeacherAddParam addParam = convertTeacherAddParam(teacherExcelImportParam,officeGradeClass);
            BaseResponse<Boolean> response = self.add(addParam);
            log.info("[{}] [批量创建] [response:{}] [addParam:{}]", methodName,JSONUtil.toJsonStr(response),JSONUtil.toJsonStr(addParam));
            if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(response.getCode())) {
                String msg = response.getMsg();
                ImportErrorRecord<TeacherExcelImportParam> errorRecord = new ImportErrorRecord();
                errorRecord.setTarget(teacherExcelImportParam);
                errorRecord.setErrorInfo(msg);
                dataCheckInfo.getErrorRecordList().add(errorRecord);
            }
        }

        importResultData.setComplete(true);
        //包含错误信息
        if (dataCheckInfo.isContainErrorRecord()) {

            List<ImportErrorRecord<TeacherExcelImportParam>> mergeErrorRecordList = new ArrayList<>(200);
            mergeErrorRecordList.addAll(importFieldErrorRecords);
            mergeErrorRecordList.addAll(importDataErrorRecords);
            progressSaveErrorRecordInfo(mergeErrorRecordList, importResultData, backendLoginUserId);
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

        Set<String> titles = downloadExcelFieldLinkedMapping.keySet();
        ExcelData data = new ExcelData();
        data.setTitles(downloadExcelTitleNameList);
        data.setName("错误信息");

        String keyStringValue = redisComponent.getKeyStringValue(downloadKey);
        if (StringUtils.isNotBlank(keyStringValue)) {
            List<ImportErrorRecord<TeacherExcelImportParam>> errorRecordList=     JSONUtil.toBean(keyStringValue, new TypeReference<List< ImportErrorRecord<TeacherExcelImportParam>>>() {
            },false);
            if(CollectionUtils.isNotEmpty(errorRecordList)){
                List<List<Object>> rows = new ArrayList<>(100);
                data.setRows(rows);
                for ( ImportErrorRecord<TeacherExcelImportParam> record : errorRecordList) {
                    List cellData = new ArrayList<>(10);
                    titles.forEach(title -> {
                        Function< ImportErrorRecord<TeacherExcelImportParam>, String> fn = downloadExcelFieldLinkedMapping.get(title);
                        String filedName = fn.apply(record);
                        cellData.add(filedName);
                    });
                    rows.add(cellData);
                }

            }
        }
        ExportExcelUtils.exportExcel(data, outputStream);
    }



    /**
     * 创建老师用户信息
     *
     * @param teacherAddParam
     * @return
     */
    private Integer createUserDataForStudent(TeacherAddParam teacherAddParam, Integer userId) {
        KtsUserData ktsUserData = new KtsUserData();
        ktsUserData.setUserId(userId);
        ktsUserData.setSource(teacherAddParam.getIdentity());

        ktsUserData.setSex(teacherAddParam.getGender().byteValue());
        ktsUserData.setBirthday(teacherAddParam.getBirthday());
        ktsUserData.setRealname(teacherAddParam.getRealName());
        ktsUserData.setAvatar(teacherAddParam.getAvatar());

        ktsUserData.setIdcard(teacherAddParam.getIdCard());
        ktsUserData.setAddress("");
        ktsUserData.setWork("");
        ktsUserData.setPosition("");
        ktsUserData.setState(true);
        EntityUtil.setEntityCreateUpdateDate(ktsUserData);
// 填充
        fillOfficeInfo(ktsUserData, teacherAddParam);
        fillRegionInfo(ktsUserData, teacherAddParam);

        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }

    private void fillOfficeInfo(KtsUserData ktsUserData, TeacherBaseParam teacherAddParam) {
        Integer schools = teacherAddParam.getOfficeGradeClass().getSchools();
        ktsUserData.setOfficeId(schools);
        //todo: 依赖组织架构
        ktsOfficeComponent.fillOfficeTreePath(schools, ktsUserData);
    }


    private void fillRegionInfo(KtsUserData ktsUserData, TeacherBaseParam teacherBaseParam) {
        List<Integer> regionCodes = teacherBaseParam.getRegionCodes();

        String regionTreeName = KtsUserDataUtil.convertRegionListToTrePath(regionCodes);
        ktsUserData.setRegionTreePath(regionTreeName);
        if (CollectionUtils.isEmpty(regionCodes)) {
            return;
        }
        Integer lastCode = regionCodes.get(regionCodes.size()-1);
        ktsUserData.setRegionCode(lastCode);
        ktsRegionComponent.fillRegionName(lastCode,ktsUserData);
    }

    // 添加学生与班级、年级关系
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
    //获得userData信息
    private KtsUserData getUserDataByUuid(Integer userDataId) {
        KtsUserData ktsUserData = userDataService.getUserDataByUserIdWithSource(userDataId);
        return ktsUserData;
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
        KtsUserEdu  ktsUserEdu = searchResult.get(0);
        return ktsUserEdu;
    }

    private TeacherDetailVo genTeacherDetailVo(KtsUsers ktsUsers, KtsUserData ktsUserData, KtsUserEdu ktsUserEdu) {
        TeacherDetailVo teacherDetailVo = new TeacherDetailVo();
        teacherDetailVo.setUuid(ktsUserData.getUuid());
        teacherDetailVo.setRealName(ktsUserData.getRealname());
        teacherDetailVo.setGender(ktsUserData.getSex().intValue());
        teacherDetailVo.setPhone(ktsUsers.getPhone());
        teacherDetailVo.setIdCard(ktsUserData.getIdcard());
        teacherDetailVo.setBirthday(ktsUserData.getBirthday());
        if (ktsUserEdu != null) {
            // 学校、年级、班级
            SchoolDto schoolDto = new SchoolDto();
            schoolDto.setSchools(ktsUserEdu.getSchoolId());
            schoolDto.setClasses(ktsUserEdu.getClassId());
            schoolDto.setGrades(ktsUserEdu.getGradeId());
            teacherDetailVo.setOfficeGradeClass(schoolDto);
            teacherDetailVo.setIdentity(ktsUserData.getSource());
        }

        String regionTreePath = ktsUserData.getRegionTreePath();
        KtsUserDataUtil.convertRegionTreePathToList(regionTreePath, teacherDetailVo::setRegionCodes);
        teacherDetailVo.setAvatar(ktsUserData.getAvatar());
        return teacherDetailVo;
    }
    public BaseResponse<Boolean> checkEditDetail(TeacherUpdateParam teacherUpdateParam) {
        //todo: 合法性检查  手机号是否已存在
        return BaseResponse.success(true);
    }

    private void updateUserData(TeacherUpdateParam teacherUpdateParam) {
        Integer uuid = teacherUpdateParam.getUuid();
        KtsUserData updateData = new KtsUserData();
        EntityUtil.setEntityUpdateDate(updateData);
        updateData.setUuid(uuid);
        updateData.setSex(teacherUpdateParam.getGender().byteValue());
        updateData.setRealname(teacherUpdateParam.getRealName());
        updateData.setAvatar(teacherUpdateParam.getAvatar());
        updateData.setBirthday(teacherUpdateParam.getBirthday());

        updateData.setIdcard(teacherUpdateParam.getIdCard());

        fillRegionInfo(updateData, teacherUpdateParam);
        fillOfficeInfo(updateData, teacherUpdateParam);
        int i = ktsUserDataMapper.updateByPrimaryKeySelective(updateData);
    }
    private void updateUser(TeacherUpdateParam teacherUpdateParam) {
        final String phone = teacherUpdateParam.getPhone();
        KtsUserData ktsUserData = getUserDataByUuid(teacherUpdateParam.getUuid());
        Integer userId = ktsUserData.getUserId();
        KtsUsers ktsUsers = getUserById(userId);
        if (ktsUsers.getPhone().equals(phone)) {
            return;
        }
        ktsUserService.updateUserPhoneByUserId(userId,phone);
    }



    private void updateHasDepts(TeacherUpdateParam studentUpdateParam) {
        Integer uuid = studentUpdateParam.getUuid();
        SchoolDto officeGradeClass = studentUpdateParam.getOfficeGradeClass();
        Integer grades = officeGradeClass.getGrades();
        Integer classes = officeGradeClass.getClasses();
        List<Integer> deptIdList = Lists.newArrayList(grades, classes);

        Example example = new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("modelId", uuid)
                .andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        PageHelper.startPage(1, 2);
        List<KtsHasDepts> ktsHasDepts = ktsHasDeptsMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsHasDepts)) {
            //添加操作
            createHshDepts(uuid, officeGradeClass);
            return;
        }
        //目前业务场景不应出现下标越界
        for (int i = 0; i < deptIdList.size(); i++) {
            Integer deptId = deptIdList.get(i);
            KtsHasDepts updateData = ktsHasDepts.get(i);
            updateData.setDeptId(deptId);
            int updateState = ktsHasDeptsMapper.updateByPrimaryKeySelective(updateData);
        }
    }

    private void progressSaveErrorRecordInfo(List<ImportErrorRecord<TeacherExcelImportParam>> importErrorRecords, ImportResultData importResultData, Integer userId) {
        //保存错误信息到redis中
        List<String> errorRecordList = importErrorRecords.stream().map(ImportErrorRecord::getErrorInfo).collect(Collectors.toList());
        importResultData.setErrorRecordList(errorRecordList);
        String recordStoreKey = saveErrorRecordInfoToRedis(importErrorRecords, userId);
        importResultData.setDownloadErrorInfoKey(recordStoreKey);
        importResultData.setComplete(false);
    }

    private String saveErrorRecordInfoToRedis(List<ImportErrorRecord<TeacherExcelImportParam>> importErrorRecords, Integer userId) {
        String recordJson = JSONUtil.toJsonStr(importErrorRecords);
        String key = format("%s-%s-%s", System.currentTimeMillis(), UUID.randomUUID(true).toString(), userId);
        //后面优化到set中
        redisComponent.setKeyStringValue(key, recordJson, 1, TimeUnit.HOURS);
        return key;
    }
    /**
     * 检查导入数据的字段
     *
     * @param importParams
     * @return
     */
    private CheckInfo<TeacherExcelImportParam> checkImportExcelField(List<TeacherExcelImportParam> importParams) {
        List<TeacherExcelImportParam> passList = new ArrayList<>(importParams.size());
        List<ImportErrorRecord<TeacherExcelImportParam>> errorRecordList = new ArrayList<>(100);
        Set<String> phoneRepeatSet = new HashSet<>();
        Set<String> idCardRepeatSet = new HashSet<>();
       CheckInfo<TeacherExcelImportParam> checkInfo = new CheckInfo();
        for (int i = 0; i < importParams.size(); i++) {
            int index = i + 1;
            TeacherExcelImportParam importParam = importParams.get(i);
            String identity = importParam.getIdentity();
            SchoolDto officeGradeClass = importParam.getOfficeGradeClass();
            String realName = StringUtils.trim(importParam.getRealName());
            String phone = StringUtils.trim(importParam.getPhone());
            String idCard = StringUtils.trim(importParam.getIdCard());
            Integer schoolsId = officeGradeClass.getSchools();
            List<Integer> region = importParam.getRegion();

            String prefixText = ""; //String.format("第%s行", index);
            StringJoiner errorMsg = new StringJoiner(";", "", ";");
            boolean isWarn = false;
            //学生姓名检查
            if (StringUtils.isEmpty(realName)) {
                isWarn = true;
                errorMsg.add(format("学生姓名不能为空"));
            }

            //手机号检查
            if (StringUtils.isNotBlank(phone)) {
                if (phoneRepeatSet.contains(phone)) {
                    isWarn = true;
                    errorMsg.add(format("excel中手机号重复"));
                } else if (phone.length() != 11) {
                    isWarn = true;
                    errorMsg.add(format("手机号格式不正确"));
                } else {
                    phoneRepeatSet.add(phone);
                }
            }


            //身份证检查
            if (StringUtils.isEmpty(idCard)) {
                isWarn = true;
                errorMsg.add(format("证件号为空"));
            } else {
                if (idCardRepeatSet.contains(idCard)) {
                    isWarn = true;
                    errorMsg.add(format("excel中身份证重复"));
                } else {
                    idCardRepeatSet.add(idCard);
                }
            }

            //学校id检查
            if (Objects.isNull(schoolsId)) {
                checkInfo.setFail(true);
                String failMsg = prefixText.concat("学校id为空");
                checkInfo.setFailMsg(failMsg);
                break;
            }
            if (StringUtils.isEmpty(identity)) {
                checkInfo.setFail(true);
                String failMsg = prefixText.concat("身份为空");
                checkInfo.setFailMsg(failMsg);
                break;
            }
            if (!identityMap.containsKey(identity)) {
                checkInfo.setFail(true);
                String warnMsg = format("无效身份信息。身份信息只能是:%s",StringUtils.join(identityMap.keySet(),"、"));
                String failMsg = prefixText.concat(warnMsg);
                checkInfo.setFailMsg(failMsg);
                break;
            }
        //区域信息验证
            if (CollectionUtils.isEmpty(region)) {
                checkInfo.setFail(true);
                String warnMsg = format("区域信息不能为空");
                String failMsg = prefixText.concat(warnMsg);
                checkInfo.setFailMsg(failMsg);
                break;
            }
            if (region.size() != 3) {
                checkInfo.setFail(true);
                String warnMsg = format("区域信息层级不正确");
                String failMsg = prefixText.concat(warnMsg);
                checkInfo.setFailMsg(failMsg);
                break;
            }
            if (isWarn) {
               ImportErrorRecord<TeacherExcelImportParam> errorRecord = new ImportErrorRecord();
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
    /**
     * 核实待导入数据的有效性
     *
     * @param passList
     * @return
     */
    private  CheckInfo<TeacherExcelImportParam> checkImportExcelData(List< TeacherExcelImportParam> passList, Integer officeId) {
        //
         CheckInfo< TeacherExcelImportParam> checkInfo = new  CheckInfo();
        List< TeacherExcelImportParam> validList = new ArrayList<>(passList.size());
        List< ImportErrorRecord< TeacherExcelImportParam>> errorRecordList = new ArrayList<>(100);
        //班级、年级所搜器
        //KtsDeptComponent.DeptInfoSearcher searcherGraderWithClass = ktsDeptComponent.genDeptInfoSearcherGraderWithClassBySchoolId(officeId);
        //核实手机号 和证件号
        List<String> idCardCollect = passList.stream().map( TeacherExcelImportParam::getIdCard).collect(Collectors.toList());

        List<String> phoneCollect = passList.stream().map( TeacherExcelImportParam::getPhone).filter(StringUtils::isNotEmpty).collect(Collectors.toList());

        Set<String> existPhoneSet = new HashSet<>();
        Set<String> existIdCardSet = new HashSet<>();


        if (CollectionUtils.isNotEmpty(phoneCollect)) {
            List<KtsUsers> usersListForPhone = getUsersListByPhone(phoneCollect);
            existPhoneSet = usersListForPhone.stream().map(KtsUsers::getPhone).collect(Collectors.toSet());
        }

        if (CollectionUtils.isNotEmpty(idCardCollect)) {
            List<KtsUserData> userDataListForIdCard = getUserDataListByIdCard(idCardCollect);
            existIdCardSet = userDataListForIdCard.stream().map(KtsUserData::getIdcard).collect(Collectors.toSet());
        }


        for (int i = 0; i < passList.size(); i++) {
            StringJoiner errorMsg = new StringJoiner(";");
            boolean isWarn = false;
             TeacherExcelImportParam  TeacherExcelImportParam = passList.get(i);
            String phone =  TeacherExcelImportParam.getPhone();
            String idCard =  TeacherExcelImportParam.getIdCard();

            //手机号验证  增加手机号为空判断
            if (existPhoneSet.contains(phone)) {
                errorMsg.add(format("手机号[%s]已存在", phone));
                isWarn = true;
            }

            //身份证验证
            if (existIdCardSet.contains(idCard)) {
                errorMsg.add(format("身份证号[%s]已存在", idCard));
                isWarn = true;
            }

            //排除不符合条件的数据
            if (isWarn) {
                 ImportErrorRecord errorRecord = new  ImportErrorRecord();
                errorRecord.setTarget( TeacherExcelImportParam);
                errorRecord.setErrorInfo(errorMsg.toString());
                errorRecordList.add(errorRecord);
            } else {
                validList.add( TeacherExcelImportParam);
            }
        }

        checkInfo.setErrorRecordList(errorRecordList);
        checkInfo.setValidList(validList);
        return checkInfo;
    }

    private TeacherAddParam convertTeacherAddParam(TeacherExcelImportParam importParam, SchoolDto schoolDto) {
        SchoolDto officeGradeClass = importParam.getOfficeGradeClass();
        Integer schoolsId = officeGradeClass.getSchools();

        String realName = importParam.getRealName();
        String gender = importParam.getGender();
        String phone = importParam.getPhone();
        GenderTypeEnum genderTypeEnum = GenderUtil.getGenderByChineseName(gender, true);
        String birthdayParam = importParam.getBirthday();
        Date birthdayDate = DateUtil.parseStrToDate(birthdayParam, DateUtil.DATE_FORMAT_YYYYMMDD);;
        String idCard = importParam.getIdCard();
        List<Integer> region =importParam.getRegion();
        String importParamIdentity = importParam.getIdentity();
        String identity = identityMap.get(importParamIdentity);
//        SchoolDto schoolDto = new SchoolDto();
//        schoolDto.setSchools(schoolsId);
//        schoolDto.setClasses(classesId);
//        schoolDto.setGrades(grandeId);

        TeacherAddParam addParam = new TeacherAddParam();
        addParam.setRealName(realName);
        addParam.setIdCard(idCard);
        addParam.setBirthday(birthdayDate);
        addParam.setGender(genderTypeEnum.getCode());
        addParam.setPhone(phone);
        addParam.setOfficeGradeClass(schoolDto);
        addParam.setAvatar("");
        addParam.setRegionCodes(region);
        addParam.setIdentity(identity);
        return addParam;
    }
    private List<KtsUsers> getUsersListByPhone(Collection<String> phones) {
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andIn("phone", phones)
                .andIsNull("deletedAt");
        List<KtsUsers> searchResult = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return new ArrayList<>();
        }
        return searchResult;
    }
    private List<KtsUserData> getUserDataListByIdCard(Collection<String> idCards) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("idcard", idCards)
                .andIsNull("deletedAt");
        ;
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return new ArrayList<>();
        }
        return searchResult;
    }
}
