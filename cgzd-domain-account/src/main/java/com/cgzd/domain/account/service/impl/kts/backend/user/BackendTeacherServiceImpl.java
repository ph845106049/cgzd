package com.cgzd.domain.account.service.impl.kts.backend.user;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.ImportResultData;
import com.cgzd.common.account.vo.kts.userdata.TeacherDetailVo;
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
import com.cgzd.domain.account.service.kts.backend.user.BackendTeacherService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 老师管理
 * @author dlkang
 * @create 2022/3/2 18:33
 * @description
 */
@Service
@Slf4j
public class BackendTeacherServiceImpl implements BackendTeacherService {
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
    private KtsUserService ktsUserService;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private BackendTeacherService self;
    @Override
    public BaseResponse<Boolean> add(TeacherAddParam teacherAddParam) {
        //todo: 业务合法性检查，例如 手机号是否已存在
        SchoolDto officeGradeClass = teacherAddParam.getOfficeGradeClass();

        Integer userId = createUser(teacherAddParam);
        Integer userDataId = createUserDataForStudent(teacherAddParam, userId);
        // 添加学生与学校班级关系
        createStudentEdu(userDataId, userId, officeGradeClass);
        // 删除已存在的 学生与班级、年级关系
        //   delHashDepts(userDataId);
        // 添加学生与班级、年级关系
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
    public BaseResponse<Boolean> editDetail(TeacherUpdateParam teacherUpdateParam) {
        //todo: 合法性检查  手机号是否已存在
        BaseResponse<Boolean> checkRes = checkEditDetail(teacherUpdateParam);
        if (!checkRes.getData()) {
            return checkRes;
        }
        // userData  头像、姓名、地区、生日、学号、身份证 性别
        updateUserData(teacherUpdateParam);
        // kts_users:手机号
        updateUser(teacherUpdateParam);
        // kts_user_edu 获得学校、年级、班级信息， 用uuid 更新 只有一条
        updateUserEdu(teacherUpdateParam);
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
        teacherSearchParam.setSource(KtsSourceEnum.STUDENT.getName());
        Page<TeacherSearchResultDto> page = PageHelper.startPage(pageNum, pageSize);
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
        return null;
    }

    private Integer createUser(TeacherAddParam teacherAddParam) {
        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(teacherAddParam.getPhone());
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        Integer id = ktsUsers.getId();
        return id;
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

    private void fillOfficeInfo(KtsUserData ktsUserData, TeacherAddParam teacherAddParam) {
        Integer schools = teacherAddParam.getOfficeGradeClass().getSchools();
        ktsUserData.setOfficeId(schools);
        //todo: 依赖组织架构
        ktsUserData.setOfficeTreePath(",27,41,");
    }

    private void fillRegionInfo(KtsUserData ktsUserData, TeacherAddParam teacherAddParam) {
        List<Integer> regionCodes = teacherAddParam.getRegionCodes();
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
    // 添加教室与学校班级关系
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
        KtsUserData ktsUserData = userDataService.getUserDataByUuid(userDataId);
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
        KtsUserEdu ktsUserEdu = searchResult.get(0);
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
        teacherDetailVo.setStudentNo(ktsUserData.getStudentNo());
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
        if (StringUtils.isNotBlank(regionTreePath)) {
            List<Integer> regionCodes = Arrays.stream(regionTreePath.split(",")).map(NumberUtils::toInt).collect(Collectors.toList());
            teacherDetailVo.setRegionCodes(regionCodes);
        }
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

    private void updateUserEdu(TeacherUpdateParam studentUpdateParam) {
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
}
