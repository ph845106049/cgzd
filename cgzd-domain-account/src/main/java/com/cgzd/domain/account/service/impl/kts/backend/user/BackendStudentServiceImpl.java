package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.Enum.dictionary.GenderTypeEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.RedisComponent;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.entity.kts.KtsHasDepts;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserEdu;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDeptsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserEduMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendStudentService;
import com.cgzd.domain.account.util.DateUtil;
import com.cgzd.domain.account.util.EntityUtil;
import com.cgzd.domain.account.util.GenderUtil;
import com.cgzd.domain.account.util.excel.ExcelData;
import com.cgzd.domain.account.util.excel.ExportExcelUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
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

/**
 * @author wangnan
 * @create 2022/2/8
 */
@Slf4j
@Service
public class BackendStudentServiceImpl implements BackendStudentService {
    @Resource
    private KtsUserEduMapper ktsUserEduMapper;
    @Resource
    private KtsHasDeptsMapper ktsHasDeptsMapper;
    @Resource
    private KtsUserDataMapper ktsUserDataMapper;
    @Resource
    private KtsUsersMapper ktsUsersMapper;
    @Resource
    private KtsBackendUserSearchMapper ktsBackendUserSearchMapper;
    @Resource
    private KtsOfficeComponent ktsOfficeComponent;
    @Resource
    private KtsDeptComponent ktsDeptComponent;
    @Resource
    private RedisComponent redisComponent;
    @Resource
    private BackendStudentService self;
    private LinkedHashMap<String, Function<ImportErrorRecord<StudentExcelImportParam>,String>> downloadExcelFieldLinkedMapping = new LinkedHashMap<>();
    private List<String> downloadExcelTitleNameList = new ArrayList<>();

    @Data
    private static class ImportErrorRecord<E> {
        private E target;
        private String errorInfo;
    }

    @Data
    private static class CheckInfo<E> {
        private List<ImportErrorRecord<E>> errorRecordList = new ArrayList<>();
        private List<StudentExcelImportParam> validList;
        private boolean isFail;
        private String failMsg;

        public boolean isContainErrorRecord() {
            return CollectionUtils.isNotEmpty(errorRecordList);
        }
    }

    private final String EXCEL_DOWNLOAD_TITLE_STUDENT_NAME = "姓名";
    private final String EXCEL_DOWNLOAD_TITLE_GENDER = "性别";
    private final String EXCEL_DOWNLOAD_TITLE_PHONE = "手机号";
    private final String EXCEL_DOWNLOAD_TITLE_ID_CARD = "身份证号";
    private final String EXCEL_DOWNLOAD_TITLE_BIRTHDAY = "出生日期";
    private final String EXCEL_DOWNLOAD_TITLE_STUDENT_NO = "学号";
    private final String EXCEL_DOWNLOAD_TITLE_GRADE_NAME = "年级";
    private final String EXCEL_DOWNLOAD_TITLE_CLASS_NAME = "班级";
    private final String EXCEL_DOWNLOAD_TITLE_ERROR_INFO = "错误信息";

    @PostConstruct
    public void init(){
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_STUDENT_NAME,(t)->t.getTarget().getRealName());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_GENDER,(t)->t.getTarget().getGender());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_PHONE,(t)->t.getTarget().getPhone());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_ID_CARD,(t)->t.getTarget().getIdCard());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_BIRTHDAY,(t)->t.getTarget().getBirthday());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_STUDENT_NO,(t)->t.getTarget().getStudentNo());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_GRADE_NAME,(t)->t.getTarget().getGradesName());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_CLASS_NAME,(t)->t.getTarget().getClassesName());
        downloadExcelFieldLinkedMapping.put(EXCEL_DOWNLOAD_TITLE_ERROR_INFO,(t)->t.getErrorInfo());
        downloadExcelTitleNameList = downloadExcelFieldLinkedMapping.keySet().stream().collect(Collectors.toList());
    }
    /**
     * 添加
     * {"code":200,"message":"保存成功"}
     *
     * @param studentAddParam
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class)
    public BaseResponse<Boolean> add(StudentAddParam studentAddParam) {

        //todo: 业务合法性检查，例如 手机号是否已存在
        SchoolDto officeGradeClass = studentAddParam.getOfficeGradeClass();

        Integer userId = createUser(studentAddParam);
        Integer userDataId = createUserDataForStudent(studentAddParam, userId);
        // 添加学生与学校班级关系
        createStudentEdu(userDataId, userId, officeGradeClass);
        // 删除已存在的 学生与班级、年级关系
        //   delHashDepts(userDataId);
        // 添加学生与班级、年级关系
        createHshDepts(userDataId, officeGradeClass);
        return BaseResponse.success(true);
    }

    private void delHashDepts(Integer userDataId) {
        Example example = new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("modelId", userDataId)
                .andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        int i = ktsHasDeptsMapper.deleteByExample(example);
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

    // 添加学生与学校班级关系
    private void createStudentEdu(Integer userDataId, Integer userId, SchoolDto schoolDto) {
        KtsUserEdu ktsUserEdu = new KtsUserEdu();
        ktsUserEdu.setUuid(userDataId);
        ktsUserEdu.setUserId(userId);
        //todo: 依赖组织架构 通过学校id获得对应的教育局id(pid)
        ktsUserEdu.setBureauId(27);
        ktsUserEdu.setSchoolId(schoolDto.getSchools());
        ktsUserEdu.setGradeId(schoolDto.getGrades());
        ktsUserEdu.setClassId(schoolDto.getClasses());
        EntityUtil.setEntityCreateUpdateDate(ktsUserEdu);
        int i = ktsUserEduMapper.insertSelective(ktsUserEdu);
    }

    private Integer createUser(StudentAddParam studentAddParam) {
        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(studentAddParam.getPhone());
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        Integer id = ktsUsers.getId();
        return id;
    }

    /**
     * 创建学生用户信息
     *
     * @param studentAddParam
     * @return
     */
    private Integer createUserDataForStudent(StudentAddParam studentAddParam, Integer userId) {
        KtsUserData ktsUserData = new KtsUserData();
        ktsUserData.setUserId(userId);
        ktsUserData.setSource("student");

        ktsUserData.setSex(studentAddParam.getGender().byteValue());
        ktsUserData.setBirthday(studentAddParam.getBirthday());
        ktsUserData.setRealname(studentAddParam.getRealName());
        ktsUserData.setAvatar(studentAddParam.getAvatar());

        ktsUserData.setIdcard(studentAddParam.getIdCard());
        ktsUserData.setStudentNo(studentAddParam.getStudentNo());
        ktsUserData.setAddress("");
        ktsUserData.setWork("");
        ktsUserData.setPosition("");
        ktsUserData.setState(true);
        EntityUtil.setEntityCreateUpdateDate(ktsUserData);
// 填充
        fillOfficeInfo(ktsUserData, studentAddParam);
        fillRegionInfo(ktsUserData, studentAddParam);

        // ktsUserData.getNickname() 使用字段默认值'' 即可
        // ktsUserData.setAge(studentAddParam.geta); 使用字段默认值0即可
        // ktsUserData.setStatus(); 使用字段默认值1即可
        // ktsUserData.setIdentity(); 使用字段默认值teacher即可


        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }

    private void fillOfficeInfo(KtsUserData ktsUserData, StudentAddParam studentAddParam) {
        Integer schools = studentAddParam.getOfficeGradeClass().getSchools();
        ktsUserData.setOfficeId(schools);
        //todo: 依赖组织架构
        ktsUserData.setOfficeTreePath(",27,41,");
    }

    private void fillRegionInfo(KtsUserData ktsUserData, StudentAddParam studentAddParam) {
        List<Integer> regionCodes = studentAddParam.getRegionCodes();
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

    /**
     * 搜索
     *
     * @param studentSearchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<StudentSearchResultDto>> search(StudentSearchParam studentSearchParam) {

        Integer classes = studentSearchParam.getClasses();
        Integer pageNum = studentSearchParam.getPageNum();
        Integer pageSize = studentSearchParam.getPageSize();
        studentSearchParam.setSource(KtsSourceEnum.STUDENT.getName());
        Page<StudentSearchResultDto> page = PageHelper.startPage(pageNum, pageSize);
        List<StudentSearchResultDto> searchDataList = new ArrayList<>();

        // 班级id 不为空,
        if (Objects.nonNull(classes)) {
            searchDataList = ktsBackendUserSearchMapper.searchUserDataWithUsersAndHasDepts(studentSearchParam);
        } else {
            searchDataList = ktsBackendUserSearchMapper.searchUserDataWithUsers(studentSearchParam);
        }
        if (CollectionUtils.isNotEmpty(searchDataList)) {
            List<Integer> shcoolIds = searchDataList.stream().map(StudentSearchResultDto::getSchoolsId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            List<Integer> uuidList = searchDataList.stream().map(StudentSearchResultDto::getUuid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            //班级id、年级id  has_dept
            List<KtsHasDepts> depListForClassWithGrade = getDepListForClassWithGrade(uuidList);
            if (CollectionUtils.isNotEmpty(depListForClassWithGrade)) {
                List<Integer> deptIdList = depListForClassWithGrade.stream().map(KtsHasDepts::getDeptId).distinct().collect(Collectors.toList());
                Map<Long, List<KtsHasDepts>> modelIdGroup = depListForClassWithGrade.stream().collect(Collectors.groupingBy(KtsHasDepts::getModelId));
                Map<Integer, DeptInfoDto> deptInfoDtoMap = ktsDeptComponent.getDeptInfoMapByIds(deptIdList);
                Map<Integer, OfficeInfoDto> officeInfoMap = ktsOfficeComponent.getOfficeInfoMapByIds(shcoolIds);
                searchDataList.forEach(item -> {
                    long uuid = item.getUuid().longValue();
                    Integer schoolsId = item.getSchoolsId();
                    List<KtsHasDepts> ktsHasDepts = modelIdGroup.get(uuid);
                    if (CollectionUtils.isEmpty(ktsHasDepts)) {
                        return;
                    }
                    for (KtsHasDepts ktsHasDept : ktsHasDepts) {
                        Integer deptId = ktsHasDept.getDeptId();
                        DeptInfoDto deptInfoDto = deptInfoDtoMap.get(deptId);
                        if (deptInfoDto == null) {
                            continue;
                        }
                        String type = deptInfoDto.getType();
                        String deptName = deptInfoDto.getName();
                        String remark = deptInfoDto.getNameAlias();
                        if (KtsDeptComponent.TYPE_CLASS.equals(type)) {
                            item.setClassesName(deptName);
                            item.setRemark(remark);
                        } else if (KtsDeptComponent.TYPE_GRADE.equals(type)) {
                            item.setGradesName(deptName);
                        }
                        OfficeInfoDto officeInfoDto = officeInfoMap.get(schoolsId);
                        if (Objects.nonNull(officeInfoDto)) {
                            String name = officeInfoDto.getName();
                            item.setSchoolsName(name);
                        }
                    }
                });
            }

        }

        PageResult pageResult = new PageResult();
        pageResult.setPageDataList(searchDataList);
        pageResult.setTotal(page.getTotal());

        return BaseResponse.success(pageResult);
    }

    // 获得班级id、年级id
    private List<KtsHasDepts> getDepListForClassWithGrade(Collection<Integer> uuidIds) {
        Example example = new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("modelId", uuidIds);
        List<KtsHasDepts> ktsHasDepts = ktsHasDeptsMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsHasDepts)) {
            return new ArrayList<>();
        }

        return ktsHasDepts;
    }

    /**
     * 查询详情
     *
     * @param userDataId
     * @return
     */
    @Override
    public BaseResponse<StudentDetailVo> getDetail(Integer userDataId) {
        // userData  头像、姓名、地区、生日、学号、身份证 性别
        // kts_users:手机号
        // kts_user_edu 获得学校、年级、班级信息
        KtsUserData ktsUserData = getUserDataByUuid(userDataId);
        if (ktsUserData == null) {
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), "未找到用户信息");
        }
        Integer userId = ktsUserData.getUserId();
        KtsUsers ktsUsers = getUserById(userId);
        KtsUserEdu ktsUserEdu = getUserEduByUuid(userDataId);
        StudentDetailVo studentDetailVo = genStudentDetailVo(ktsUsers, ktsUserData, ktsUserEdu);
        return BaseResponse.success(studentDetailVo);
    }

    private StudentDetailVo genStudentDetailVo(KtsUsers ktsUsers, KtsUserData ktsUserData, KtsUserEdu ktsUserEdu) {
        StudentDetailVo studentDetailVo = new StudentDetailVo();
        studentDetailVo.setUuid(ktsUserData.getUuid());
        studentDetailVo.setRealName(ktsUserData.getRealname());
        studentDetailVo.setGender(ktsUserData.getSex().intValue());
        studentDetailVo.setPhone(ktsUsers.getPhone());
        studentDetailVo.setIdCard(ktsUserData.getIdcard());
        studentDetailVo.setBirthday(ktsUserData.getBirthday());
        studentDetailVo.setStudentNo(ktsUserData.getStudentNo());
        if (ktsUserEdu != null) {
            // 学校、年级、班级
            SchoolDto schoolDto = new SchoolDto();
            schoolDto.setSchools(ktsUserEdu.getSchoolId());
            schoolDto.setClasses(ktsUserEdu.getClassId());
            schoolDto.setGrades(ktsUserEdu.getGradeId());
            studentDetailVo.setOfficeGradeClass(schoolDto);
        }


        String regionTreePath = ktsUserData.getRegionTreePath();
        if (StringUtils.isNotBlank(regionTreePath)) {
            List<Integer> regionCodes = Arrays.stream(regionTreePath.split(",")).map(NumberUtils::toInt).collect(Collectors.toList());
            studentDetailVo.setRegionCodes(regionCodes);
        }
        studentDetailVo.setAvatar(ktsUserData.getAvatar());
        return studentDetailVo;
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

    private KtsUsers getUserById(Integer userId) {
        Example example = new Example(KtsUsers.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("id", userId);
        PageHelper.startPage(1, 1);
        List<KtsUsers> searchResult = ktsUsersMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUsers ktsUsers = searchResult.get(0);
        return ktsUsers;

    }

    //获得userData信息
    private KtsUserData getUserDataByUuid(Integer userDataId) {
        Example example = new Example(KtsUserData.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("uuid", userDataId);
        PageHelper.startPage(1, 1);
        List<KtsUserData> searchResult = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchResult)) {
            return null;
        }
        KtsUserData ktsUserData = searchResult.get(0);
        return ktsUserData;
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

    /**
     * 修改
     *
     * @param studentUpdateParam
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class)
    public BaseResponse<Boolean> editDetail(StudentUpdateParam studentUpdateParam) {
        //todo: 合法性检查  手机号是否已存在
        BaseResponse<Boolean> checkRes = checkEditDetail(studentUpdateParam);
        if (!checkRes.getData()) {
            return checkRes;
        }
        // userData  头像、姓名、地区、生日、学号、身份证 性别
        updateUserData(studentUpdateParam);
        // kts_users:手机号
        updateUser(studentUpdateParam);
        // kts_user_edu 获得学校、年级、班级信息， 用uuid 更新 只有一条
        updateUserEdu(studentUpdateParam);
        // 学生与年级和班级关系
        updateHasDepts(studentUpdateParam);
        return BaseResponse.success(true);
    }

    private void updateHasDepts(StudentUpdateParam studentUpdateParam) {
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

    private void updateUserEdu(StudentUpdateParam studentUpdateParam) {
        Integer uuid = studentUpdateParam.getUuid();
        SchoolDto officeGradeClass = studentUpdateParam.getOfficeGradeClass();
        Integer schools = officeGradeClass.getSchools();
        Integer grades = officeGradeClass.getGrades();
        Integer classes = officeGradeClass.getClasses();

        Example example = new Example(KtsUserEdu.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("uuid", uuid);
        PageHelper.startPage(1, 1);
        List<KtsUserEdu> searchDataList = ktsUserEduMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchDataList)) {
            return;
        }
        KtsUserEdu updateData = searchDataList.get(0);
        updateData.setSchoolId(schools);
        updateData.setGradeId(grades);
        updateData.setClassId(classes);
        EntityUtil.setEntityUpdateDate(updateData);
        int i = ktsUserEduMapper.updateByPrimaryKeySelective(updateData);
    }

    private void updateUser(StudentUpdateParam studentUpdateParam) {
        final String phone = studentUpdateParam.getPhone();
        KtsUserData ktsUserData = getUserDataByUuid(studentUpdateParam.getUuid());
        Integer userId = ktsUserData.getUserId();
        KtsUsers ktsUsers = getUserById(userId);
        if (ktsUsers.getPhone().equals(phone)) {
            return;
        }
        KtsUsers updateData = new KtsUsers();
        updateData.setId(userId);
        updateData.setPhone(phone);
        EntityUtil.setEntityUpdateDate(updateData);

        int i = ktsUsersMapper.updateByPrimaryKeySelective(updateData);
    }

    private void updateUserData(StudentUpdateParam studentUpdateParam) {
        Integer uuid = studentUpdateParam.getUuid();
        KtsUserData updateData = new KtsUserData();
        EntityUtil.setEntityUpdateDate(updateData);
        updateData.setUuid(uuid);
        updateData.setSex(studentUpdateParam.getGender().byteValue());
        updateData.setRealname(studentUpdateParam.getRealName());
        updateData.setAvatar(studentUpdateParam.getAvatar());
        updateData.setBirthday(studentUpdateParam.getBirthday());
//        updateData.setRegionCode();
//        updateData.setRegionTreePath();
//        updateData.setRegionTreeName();
        updateData.setIdcard(studentUpdateParam.getIdCard());
        updateData.setStudentNo(studentUpdateParam.getStudentNo());
//        updateData.setOfficeId();
//        updateData.setOfficeTreePath();
        fillRegionInfo(updateData, studentUpdateParam);
        fillOfficeInfo(updateData, studentUpdateParam);
        int i = ktsUserDataMapper.updateByPrimaryKeySelective(updateData);
    }

    public BaseResponse<Boolean> checkEditDetail(StudentUpdateParam studentUpdateParam) {
        //todo: 合法性检查  手机号是否已存在

        return BaseResponse.success(true);
    }

    private BaseResponse<Boolean> editStatus(Integer uuid, boolean status) {
        KtsUserData ktsUserData = getUserDataByUuid(uuid);
        if (ktsUserData == null) {
            String warnMsg = String.format("%s用户信息不存在", uuid);
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        KtsUserData update = new KtsUserData();
        update.setUuid(uuid);
        update.setStatus(status);
        EntityUtil.setEntityUpdateDate(update);
        int i = ktsUserDataMapper.updateByPrimaryKeySelective(update);
        return BaseResponse.success(true);
    }

    /**
     * 设置状态-激活
     *
     * @param uuid
     * @return
     */
    @Override
    public BaseResponse<Boolean> editStatusEnabled(Integer uuid) {
        return editStatus(uuid, true);
    }

    /**
     * 设置状态-冻结
     *
     * @param uuid
     * @return
     */
    @Override
    public BaseResponse<Boolean> editStatusDisabled(Integer uuid) {
        return editStatus(uuid, false);
    }


    /**
     * 核实待导入数据的有效性
     *
     * @param passList
     * @return
     */
    private CheckInfo<StudentExcelImportParam> checkImportExcelData(List<StudentExcelImportParam> passList, Integer officeId) {
        //
        CheckInfo<StudentExcelImportParam> checkInfo = new CheckInfo();
        List<StudentExcelImportParam> validList = new ArrayList<>(passList.size());
        List<ImportErrorRecord<StudentExcelImportParam>> errorRecordList = new ArrayList<>(100);
        //班级、年级所搜器
        KtsDeptComponent.DeptInfoSearcher searcherGraderWithClass = ktsDeptComponent.genDeptInfoSearcherGraderWithClassBySchoolId(officeId);
        //核实手机号 和证件号
        List<String> idCardCollect = passList.stream().map(StudentExcelImportParam::getIdCard).collect(Collectors.toList());

        List<String> phoneCollect = passList.stream().map(StudentExcelImportParam::getPhone).filter(StringUtils::isNotEmpty).collect(Collectors.toList());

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
            StudentExcelImportParam studentExcelImportParam = passList.get(i);
            String classesName = studentExcelImportParam.getClassesName();
            String gradesName = studentExcelImportParam.getGradesName();
            String phone = studentExcelImportParam.getPhone();
            String idCard = studentExcelImportParam.getIdCard();

            //手机号验证  增加手机号为空判断
            if (existPhoneSet.contains(phone)) {
                errorMsg.add(String.format("手机号[%s]已存在", phone));
                isWarn = true;
            }

            //身份证验证
            if (existIdCardSet.contains(idCard)) {
                errorMsg.add(String.format("身份证号[%s]已存在", idCard));
                isWarn = true;
            }

            DeptInfoDto gradeDeptInfo = searcherGraderWithClass.getGradeByGradeName(gradesName);
            if (Objects.isNull(gradeDeptInfo)) {
                errorMsg.add(String.format("年级[%s]不存在", gradesName));
                isWarn = true;
            }

            DeptInfoDto classDeptInfo = searcherGraderWithClass.getClassesByGradeNameAndClassName(gradesName, classesName);
            if (Objects.isNull(classDeptInfo)) {
                errorMsg.add(String.format("班级[%s]不存在", classesName));
                isWarn = true;
            }
            //排除不符合条件的数据
            if (isWarn) {
                ImportErrorRecord errorRecord = new ImportErrorRecord();
                errorRecord.setTarget(studentExcelImportParam);
                errorRecord.setErrorInfo(errorMsg.toString());
                errorRecordList.add(errorRecord);
            } else {
                validList.add(studentExcelImportParam);
            }
        }

        checkInfo.setErrorRecordList(errorRecordList);
        checkInfo.setValidList(validList);
        return checkInfo;
    }

    /**
     * 检查导入数据的字段
     *
     * @param importParams
     * @return
     */
    private CheckInfo<StudentExcelImportParam> checkImportExcelField(List<StudentExcelImportParam> importParams) {
        List<StudentExcelImportParam> passList = new ArrayList<>(importParams.size());
        List<ImportErrorRecord<StudentExcelImportParam>> errorRecordList = new ArrayList<>(100);
        Set<String> phoneRepeatSet = new HashSet<>();
        Set<String> studentNoRepeatSet = new HashSet<>();
        Set<String> idCardRepeatSet = new HashSet<>();
        CheckInfo<StudentExcelImportParam> checkInfo = new CheckInfo();
        for (int i = 0; i < importParams.size(); i++) {
            int index = i + 1;
            StudentExcelImportParam importParam = importParams.get(i);
            String realName = StringUtils.trim(importParam.getRealName());
            String phone = StringUtils.trim(importParam.getPhone());
            String idCard = StringUtils.trim(importParam.getIdCard());
            String studentNo = StringUtils.trim(importParam.getStudentNo());
            Integer schoolsId = importParam.getSchoolsId();
            String prefixText = ""; //String.format("第%s行", index);
            StringJoiner errorMsg = new StringJoiner(";", "", ";");
            boolean isWarn = false;
            //学生姓名检查
            if (StringUtils.isEmpty(realName)) {
                isWarn = true;
                errorMsg.add(String.format("学生姓名不能为空"));
            }

            //手机号检查
            if(StringUtils.isNotBlank(phone)){
                if ( phoneRepeatSet.contains(phone)) {
                    isWarn = true;
                    errorMsg.add(String.format("excel中手机号重复"));
                } else if (phone.length() != 11) {
                    isWarn = true;
                    errorMsg.add(String.format("手机号格式不正确"));
                } else {
                    phoneRepeatSet.add(phone);
                }
            }


            //身份证检查
            if (StringUtils.isEmpty(idCard)) {
                isWarn = true;
                errorMsg.add(String.format("证件号为空"));
            } else {
                if (idCardRepeatSet.contains(idCard)) {
                    isWarn = true;
                    errorMsg.add(String.format("excel中身份证重复"));
                } else {
                    idCardRepeatSet.add(idCard);
                }
            }
            // 学号检查
            if (StringUtils.isEmpty(studentNo)) {
                isWarn = true;
                errorMsg.add(String.format("学号为空"));
            } else {
                if (studentNoRepeatSet.contains(studentNo)) {
                    isWarn = true;
                    errorMsg.add(String.format("excel中学号重复"));
                } else {
                    studentNoRepeatSet.add(studentNo);
                }
            }
            //学校id检查
            if (Objects.isNull(schoolsId)) {
                checkInfo.setFail(true);
                String failMsg = prefixText.concat("学校id为空");
                checkInfo.setFailMsg(failMsg);
                break;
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


    /**
     * 批量导入学生
     *
     * @param importParams
     * @param userId
     * @return
     */
    @Override
    public BaseResponse<ImportResultData> batchCreateForImportExcel(List<StudentExcelImportParam> importParams, Integer userId) {
        ImportResultData importResultData = new ImportResultData();
        KtsUsers ktsUsers = getUserById(userId.intValue());
        Integer officeId = ktsUsers.getOfficeId();
        if (officeId == null || officeId < 1) {
            String warnMsg = "当前用户未绑定学校信息";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        if (CollectionUtils.isEmpty(importParams)) {
            String warnMsg = "参数数据为空";
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), warnMsg);
        }
        //检查字段
        CheckInfo<StudentExcelImportParam> filedCheckInfo = checkImportExcelField(importParams);
        List<ImportErrorRecord<StudentExcelImportParam>> importFieldErrorRecords = filedCheckInfo.getErrorRecordList();
        if (filedCheckInfo.isFail()) {
            String failMsg = filedCheckInfo.getFailMsg();
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), failMsg);
        }
        //处理数据
        List<StudentExcelImportParam> passList = filedCheckInfo.getValidList();
        //全都没有通过字段信息检查
        if (CollectionUtils.isEmpty(passList)) {
            progressSaveErrorRecordInfo(filedCheckInfo.getErrorRecordList(), importResultData, officeId);
            return BaseResponse.success(importResultData);
        }
        //验证待导入的数据有效性
        CheckInfo<StudentExcelImportParam> dataCheckInfo = checkImportExcelData(passList, officeId);
        List<StudentExcelImportParam> validList = dataCheckInfo.getValidList();
        List<ImportErrorRecord<StudentExcelImportParam>> importDataErrorRecords = dataCheckInfo.getErrorRecordList();
        KtsDeptComponent.DeptInfoSearcher searcherGraderWithClass = ktsDeptComponent.genDeptInfoSearcherGraderWithClassBySchoolId(officeId);
        for (int i = 0; i < validList.size(); i++) {
            StudentExcelImportParam studentExcelImportParam = validList.get(i);
            String classesName = studentExcelImportParam.getClassesName();
            String gradesName = studentExcelImportParam.getGradesName();
            DeptInfoDto classesDeptInfo = searcherGraderWithClass.getClassesByGradeNameAndClassName(gradesName, classesName);
            Integer classId = classesDeptInfo.getId();
            DeptInfoDto gradeDeptInfo = searcherGraderWithClass.getGradeByGradeName(gradesName);
            Integer gradeId = gradeDeptInfo.getId();

        //todo: 导入数据处理
            StudentAddParam addParam = convertStudentAddParam(studentExcelImportParam, gradeId, classId);
            self.add(addParam);
        }

        if (dataCheckInfo.isContainErrorRecord()) {
            List<ImportErrorRecord<StudentExcelImportParam>> mergeErrorRecordList = new ArrayList<>(200);
            mergeErrorRecordList.addAll(importFieldErrorRecords);
            mergeErrorRecordList.addAll(importDataErrorRecords);
            progressSaveErrorRecordInfo(mergeErrorRecordList, importResultData, officeId);
        }

        return BaseResponse.success(importResultData);
    }

    @Override
    public void downloadImportErrorInfoExcel(OutputStream outputStream,String downloadKey, Integer userId) throws Exception {

        Set<String> titles = downloadExcelFieldLinkedMapping.keySet();
        ExcelData data = new ExcelData();
        data.setTitles(downloadExcelTitleNameList);
        data.setName("错误信息");

        String keyStringValue = redisComponent.getKeyStringValue(downloadKey);
        if (StringUtils.isNotBlank(keyStringValue)) {
            List<ImportErrorRecord<StudentExcelImportParam>> errorRecordList=     JSONUtil.toBean(keyStringValue, new TypeReference<List<ImportErrorRecord<StudentExcelImportParam>>>() {
            },false);
            if(CollectionUtils.isNotEmpty(errorRecordList)){
                List<List<Object>> rows = new ArrayList<>(100);
                data.setRows(rows);
                for (ImportErrorRecord<StudentExcelImportParam> record : errorRecordList) {
                    List cellData = new ArrayList<>(10);
                    titles.forEach(title -> {
                        Function<ImportErrorRecord<StudentExcelImportParam>, String> fn = downloadExcelFieldLinkedMapping.get(title);
                        String filedName = fn.apply(record);
                        cellData.add(filedName);
                    });
                    rows.add(cellData);
                }

            }
        }
        ExportExcelUtils.exportExcel(data, outputStream);
    }

    private StudentAddParam convertStudentAddParam(StudentExcelImportParam studentExcelImportParam, Integer grandeId, Integer classesId) {
        Integer schoolsId = studentExcelImportParam.getSchoolsId();

        String realName = studentExcelImportParam.getRealName();
        String gender = studentExcelImportParam.getGender();
        String phone = studentExcelImportParam.getPhone();
        GenderTypeEnum genderTypeEnum = GenderUtil.getGenderByChineseName(gender, true);
        String birthdayParam = studentExcelImportParam.getBirthday();
        Date birthdayDate = DateUtil.parseStrToDate(birthdayParam, DateUtil.DATE_FORMAT_YYYYMMDD);;
        String idCard = studentExcelImportParam.getIdCard();
        String studentNo = studentExcelImportParam.getStudentNo();

        SchoolDto schoolDto = new SchoolDto();
        schoolDto.setSchools(schoolsId);
        schoolDto.setClasses(classesId);
        schoolDto.setGrades(grandeId);

        StudentAddParam addParam = new StudentAddParam();
        addParam.setRealName(realName);
        addParam.setIdCard(idCard);
        addParam.setBirthday(birthdayDate);
        addParam.setGender(genderTypeEnum.getCode());
        if (StringUtils.isNotBlank(phone)) {
            addParam.setPhone(phone);
        }
        addParam.setStudentNo(studentNo);
        addParam.setOfficeGradeClass(schoolDto);
        addParam.setAvatar("");

        return addParam;
    }

    private void progressSaveErrorRecordInfo(List<ImportErrorRecord<StudentExcelImportParam>> importErrorRecords, ImportResultData importResultData, Integer userId) {
        //保存错误信息到redis中
        List<String> errorRecordList = importErrorRecords.stream().map(ImportErrorRecord::getErrorInfo).collect(Collectors.toList());
        importResultData.setErrorRecordList(errorRecordList);
        String recordStoreKey = saveErrorRecordInfoToRedis(importErrorRecords, userId);
        importResultData.setDownloadErrorInfoKey(recordStoreKey);
    }

    private String saveErrorRecordInfoToRedis(List<ImportErrorRecord<StudentExcelImportParam>> importErrorRecords, Integer userId) {
        String recordJson = JSONUtil.toJsonStr(importErrorRecords);
        String key = String.format("%s-%s-%s", System.currentTimeMillis(), UUID.randomUUID(true).toString(), userId);
        //后面优化到set中
        redisComponent.setKeyStringValue(key, recordJson, 1, TimeUnit.HOURS);
        return key;
    }

}
