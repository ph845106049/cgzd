package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.core.collection.ListUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentAddParam;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.entity.kts.KtsHasDepts;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserEdu;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsHasDeptsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserEduMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendStudentService;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

    /**
     * 添加
     *  {"code":200,"message":"保存成功"}
     * @param studentAddParam
     * @return
     */
    @Override
    @Transactional(rollbackFor =  Throwable.class )
    public BaseResponse<Boolean> add(StudentAddParam studentAddParam) {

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
    private Integer getRegionsCodeByCode(Integer code){
        return 110106;
    }

    /**
     * 搜索
     *
     * @param studentAddParam
     * @return
     */
    @Override
    public BaseResponse<Long> query(StudentAddParam studentAddParam) {
        return null;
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
     * @param studentAddParam
     * @return
     */
    @Override
    public BaseResponse<Long> editDetail(StudentAddParam studentAddParam) {
        return null;
    }

    /**
     * 设置状态
     *
     * @param studentAddParam
     * @return
     */
    @Override
    public BaseResponse<Long> editStatus(StudentAddParam studentAddParam) {
        return null;
    }
}
