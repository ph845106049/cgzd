package com.cgzd.domain.account.service.impl.kts.backend.user;

import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentUpdateParam;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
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
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/2/8
 */
@Slf4j
@Service
public class BackendStudentServiceImpl  implements BackendStudentService {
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
    /**
     * 添加
     *  {"code":200,"message":"保存成功"}
     * @param studentAddParam
     * @return
     */
    @Override
    @Transactional(rollbackFor =  Throwable.class )
    public BaseResponse<Boolean> add(StudentAddParam studentAddParam) {

        //todo: 业务合法性检查，例如 手机号是否已存在
        SchoolDto officeGradeClass = studentAddParam.getOfficeGradeClass();

        Integer userId = createUser(studentAddParam);
        Integer userDataId = createUserDataForStudent(studentAddParam, userId);
        // 添加学生与学校班级关系
        createStudentEdu(userDataId,userId,officeGradeClass);
        // 删除已存在的 学生与班级、年级关系
     //   delHashDepts(userDataId);
        // 添加学生与班级、年级关系
        createHshDepts(userDataId,officeGradeClass);
        return BaseResponse.success(true);
    }

    private void delHashDepts( Integer userDataId){
        Example example=new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("modelId",userDataId)
                .andEqualTo("modelType",KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        int i = ktsHasDeptsMapper.deleteByExample(example);
    }

    // 添加学生与班级、年级关系
    private void createHshDepts( Integer userDataId,SchoolDto schoolDto){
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
    private void createStudentEdu(Integer userDataId, Integer userId,SchoolDto schoolDto){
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

    private Integer createUser(StudentAddParam studentAddParam){
        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(studentAddParam.getPhone());
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        Integer id = ktsUsers.getId();
        return id;
    }

    /**
     * 创建学生用户信息
     * @param studentAddParam
     * @return
     */
    private Integer createUserDataForStudent(StudentAddParam studentAddParam, Integer userId){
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
        fillOfficeInfo(ktsUserData,studentAddParam);
        fillRegionInfo(ktsUserData,studentAddParam);

        // ktsUserData.getNickname() 使用字段默认值'' 即可
        // ktsUserData.setAge(studentAddParam.geta); 使用字段默认值0即可
        // ktsUserData.setStatus(); 使用字段默认值1即可
        // ktsUserData.setIdentity(); 使用字段默认值teacher即可


        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }

    private void fillOfficeInfo(KtsUserData ktsUserData ,StudentAddParam studentAddParam){
        Integer schools = studentAddParam.getOfficeGradeClass().getSchools();
        ktsUserData.setOfficeId(schools);
        //todo: 依赖组织架构
        ktsUserData.setOfficeTreePath(",27,41,");
    }

    private void fillRegionInfo(KtsUserData ktsUserData,StudentAddParam studentAddParam){
        List<Integer> regionCodes = studentAddParam.getRegionCodes();
        if (CollectionUtils.isEmpty(regionCodes)) {
            return ;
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
            searchDataList =  ktsBackendUserSearchMapper.searchUserDataWithUsers(studentSearchParam);
        }
        if (CollectionUtils.isNotEmpty(searchDataList)) {
            List<Integer> shcoolIds= searchDataList.stream().map(StudentSearchResultDto::getSchoolsId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            List<Integer> uuidList = searchDataList.stream().map(StudentSearchResultDto::getUuid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            //班级id、年级id  has_dept
            List<KtsHasDepts> depListForClassWithGrade = getDepListForClassWithGrade(uuidList);
            if (CollectionUtils.isNotEmpty(depListForClassWithGrade)) {
                List<Integer> deptIdList = depListForClassWithGrade.stream().map(KtsHasDepts::getDeptId).distinct().collect(Collectors.toList());
                Map<Long, List<KtsHasDepts>> modelIdGroup = depListForClassWithGrade.stream().collect(Collectors.groupingBy(KtsHasDepts::getModelId));
                Map<Integer, DeptInfoDto> deptInfoDtoMap = ktsDeptComponent.getDeptInfoMapByIds(deptIdList);
                Map<Integer, OfficeInfoDto> officeInfoMap = ktsOfficeComponent.getOfficeInfoMapByIds(shcoolIds);
                searchDataList.forEach(item->{
                    long uuid = item.getUuid().longValue();
                    Integer schoolsId = item.getSchoolsId();
                    List<KtsHasDepts> ktsHasDepts = modelIdGroup.get(uuid);
                    if (CollectionUtils.isEmpty(ktsHasDepts)) {
                        return ;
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
            return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(),"未找到用户信息");
        }
        Integer userId = ktsUserData.getUserId();
        KtsUsers ktsUsers = getUserById(userId);
        KtsUserEdu ktsUserEdu = getUserEduByUuid(userDataId);
        StudentDetailVo studentDetailVo = genStudentDetailVo(ktsUsers, ktsUserData, ktsUserEdu);
        return BaseResponse.success(studentDetailVo);
    }

    private StudentDetailVo genStudentDetailVo(KtsUsers ktsUsers,KtsUserData ktsUserData,KtsUserEdu ktsUserEdu){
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

    private KtsUsers getUserById(Integer userId){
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
    private KtsUserData getUserDataByUuid(Integer userDataId){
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

    /**
     * 修改
     *
     * @param studentUpdateParam
     * @return
     */
    @Override
    @Transactional(rollbackFor =  Throwable.class )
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

    private void updateHasDepts(StudentUpdateParam studentUpdateParam){
        Integer uuid = studentUpdateParam.getUuid();
        SchoolDto officeGradeClass = studentUpdateParam.getOfficeGradeClass();
        Integer grades = officeGradeClass.getGrades();
        Integer classes = officeGradeClass.getClasses();
        List<Integer> deptIdList = Lists.newArrayList(grades,classes);

        Example example = new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("modelId", uuid)
                .andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        PageHelper.startPage(1, 2);
        List<KtsHasDepts> ktsHasDepts = ktsHasDeptsMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsHasDepts)) {
            //添加操作
            createHshDepts(uuid,officeGradeClass);
            return ;
        }
        //目前业务场景不应出现下标越界
        for (int i = 0; i < deptIdList.size(); i++) {
            Integer deptId = deptIdList.get(i);
            KtsHasDepts updateData = ktsHasDepts.get(i);
            updateData.setDeptId(deptId);
            int updateState = ktsHasDeptsMapper.updateByPrimaryKeySelective(updateData);
        }
    }
    private void updateUserEdu(StudentUpdateParam studentUpdateParam){
        Integer uuid = studentUpdateParam.getUuid();
        SchoolDto officeGradeClass = studentUpdateParam.getOfficeGradeClass();
        Integer schools = officeGradeClass.getSchools();
        Integer grades = officeGradeClass.getGrades();
        Integer classes = officeGradeClass.getClasses();

        Example example = new Example(KtsUserEdu.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("uuid",uuid);
        PageHelper.startPage(1, 1);
        List<KtsUserEdu> searchDataList = ktsUserEduMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(searchDataList)) {
            return ;
        }
        KtsUserEdu updateData = searchDataList.get(0);
        updateData.setSchoolId(schools);
        updateData.setGradeId(grades);
        updateData.setClassId(classes);
        EntityUtil.setEntityUpdateDate(updateData);
        int i = ktsUserEduMapper.updateByPrimaryKeySelective(updateData);
    }

    private void updateUser(StudentUpdateParam studentUpdateParam){
        final String phone = studentUpdateParam.getPhone();
        KtsUserData ktsUserData = getUserDataByUuid(studentUpdateParam.getUuid());
        Integer userId = ktsUserData.getUserId();
        KtsUsers ktsUsers = getUserById(userId);
        if (ktsUsers.getPhone().equals(phone)) {
            return ;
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
}
