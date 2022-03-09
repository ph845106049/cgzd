package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.PersonalSearchBaseResultDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentBaseParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentSearchResultDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentUpdateParam;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsKinsfolkRelationEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.ParentDetailVo;
import com.cgzd.common.account.vo.kts.userdata.ParentStudentInfoVo;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.RedisComponent;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsParentChildren;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserEdu;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.mapper.kts.KtsBackendUserSearchMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDeptsMapper;
import com.cgzd.domain.account.mapper.kts.KtsParentChildrenMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserEduMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.BackendParentService;
import com.cgzd.domain.account.service.kts.backend.user.BackendStudentService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.Commons;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.LinkedMap;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/2/16
 */
@Validated
@Slf4j
@Service

public class BackendParentServiceImpl implements BackendParentService {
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
    private KtsRegionComponent ktsRegionComponent;
    @Resource
    private KtsParentChildrenMapper ktsParentChildrenMapper;
    @Resource
    private KtsUserService ktsUserService;
    @Resource
    private KtsUserDataService userDataService;
    @Resource
    private BackendStudentService backendStudentService;



    /**
     * 添加
     *
     * @param parentAddParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> add(ParentAddParam parentAddParam) {
        final String methodName = "添加家长";
        ParentStudentInfo studentInfo = parentAddParam.getStudentInfo();
        final String relation = parentAddParam.getRelation();
        // 检查家长手机号是否存在
        if (KtsKinsfolkRelationEnum.getByName(relation) == null) {
            String warn = "无效的关系值";
            log.warn("[{}] [结束] [{}] [parentAddParam:{}]", methodName, JSONUtil.toJsonStr(parentAddParam));
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warn);
        }

        String phone = parentAddParam.getPhone();
        boolean existsPhone = existsPhone(phone);
        if (existsPhone) {
            String warn = "手机号已存在";
            log.warn("[{}] [结束] [{}] [parentAddParam:{}]", methodName, JSONUtil.toJsonStr(parentAddParam));
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warn);
        }

        // 获得学生信息，判断是否存在
        Integer studentUuid = getStudentUuid(studentInfo);
        if (Objects.isNull(studentUuid)) {
            String warn = "学生信息未找到";
            log.warn("[{}] [结束] [{}] [parentAddParam:{}]", methodName, JSONUtil.toJsonStr(parentAddParam));
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warn);
        }

        // 判断学生是否绑定过当前家长关系
        KtsParentChildren relationInfo = getRelationInfo(studentUuid, relation);
        if (relationInfo != null) {
            String warn = "学生与家长关系已存在";
            log.warn("[{}] [结束] [{}] [parentAddParam:{}]", methodName, JSONUtil.toJsonStr(parentAddParam));
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warn);
        }

        // 创建user
        Integer userId = createUserByPhone(phone);
        // 创建userData
        Integer parentUuid = createUserDataForParent(parentAddParam, userId);
        // 创建学生与家长关联关系
        createRelationParentWithStudent(parentUuid, studentUuid, relation);
        return BaseResponse.success();
    }

    /**
     * 判断家长手机号是否存在
     *
     * @param phone
     * @return 存在返回 true
     */
    private boolean existsPhone(String phone) {
        KtsUsers usersForPhone = ktsUserService.getUsersByPhone(phone);
        return Objects.nonNull(usersForPhone);

    }

    /**
     * 根据学生基本信息获得学生Id
     *
     * @param studentInfo
     * @return
     */
    private Integer getStudentUuid(ParentStudentInfo studentInfo) {
        final String methodName = "根据学生基本信息获得学生Id";
        String studentRealName = studentInfo.getStudentRealName();
        String studentNo = studentInfo.getStudentNo();
        String studentIdCard = studentInfo.getStudentIdCard();
        SchoolDto officeGradeClass = studentInfo.getOfficeGradeClass();
        Example example = new Example(KtsUserData.class);
        final String source = KtsSourceEnum.STUDENT.getName();
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("idcard", studentIdCard)
                .andEqualTo("source", source)
                .andEqualTo("realname", studentRealName)
                .andEqualTo("studentNo", studentNo)
                .andIsNull("deletedAt");
        ;
        PageHelper.startPage(1, 1);
        List<KtsUserData> ktsUserDataList = ktsUserDataMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsUserDataList)) {
            log.warn("[{}] [结束] [没找到对应的userData信息] [idcard:{}] [source:{}] [realname:{}] [studentNo:{}]",
                    methodName, studentIdCard, source, studentRealName, studentNo);
            return null;
        }
        KtsUserData ktsUserData = ktsUserDataList.get(0);
        Integer studentUuid = ktsUserData.getUuid();
        Integer schools = officeGradeClass.getSchools();
        Integer grades = officeGradeClass.getGrades();
        Integer classes = officeGradeClass.getClasses();
        Example userEduExample = new Example(KtsUserEdu.class);
        //学生与学校、年级、班级关系
        Example.Criteria userEduCriteria = userEduExample.createCriteria();
        userEduCriteria
                .andEqualTo("uuid", studentUuid)
                .andEqualTo("schoolId", schools)
                .andEqualTo("gradeId", grades)
                .andEqualTo("classId", classes);
        PageHelper.startPage(1, 1);
        List<KtsUserEdu> ktsUserEdus = ktsUserEduMapper.selectByExample(userEduExample);

        if (CollectionUtils.isEmpty(ktsUserEdus)) {
            log.warn("[{}] [结束] [没找到对应的userData信息] [studentUuid:{}] [schoolId:{}] [gradeId:{}] [classId:{}]",
                    methodName, studentUuid, schools, grades, classes);
            return null;
        }
        log.info("[{}] [完成] [studentUuid:{}] [studentInfo:{}]", methodName, studentUuid, JSONUtil.toJsonStr(studentInfo));
        return studentUuid;
    }

    /**
     * 创建家长用户信息
     *
     * @param parentAddParam
     * @return
     */
    private Integer createUserDataForParent(ParentAddParam parentAddParam, Integer userId) {
        KtsUserData ktsUserData = new KtsUserData();
        ktsUserData.setUserId(userId);
        ktsUserData.setSource(KtsSourceEnum.PARENT.getName());

        ktsUserData.setBirthday(parentAddParam.getBirthday());
        ktsUserData.setRealname(parentAddParam.getRealName());
        ktsUserData.setAvatar(parentAddParam.getAvatar());

        ktsUserData.setIdcard(parentAddParam.getIdCard());
        ktsUserData.setState(true);
        EntityUtil.setEntityCreateUpdateDate(ktsUserData);
// 填充
        fillOfficeInfo(ktsUserData, parentAddParam);
        fillRegionInfo(ktsUserData, parentAddParam);

        int i = ktsUserDataMapper.insertSelective(ktsUserData);
        Integer uuid = ktsUserData.getUuid();
        return uuid;
    }

    /**
     * 创建user对象
     *
     * @param phone
     * @return
     */
    private Integer createUserByPhone(String phone) {
        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(phone);
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        Integer id = ktsUsers.getId();
        return id;
    }

    /**
     * 创建家长与学生关系
     *
     * @param parentUuid
     * @param studentUuid
     * @param relationType
     * @return
     */
    private Integer createRelationParentWithStudent(Integer parentUuid, Integer studentUuid, String relationType) {
        KtsParentChildren ktsParentChildren = new KtsParentChildren();
        ktsParentChildren.setParentUuid(parentUuid);
        ktsParentChildren.setChildrenUuid(studentUuid);
        ktsParentChildren.setType(relationType);

        int i = ktsParentChildrenMapper.insertSelective(ktsParentChildren);
        return ktsParentChildren.getId();
    }

    /**
     * 获得学生的家长关系
     *
     * @param studentUuid
     * @param relationType
     * @return
     */
    private KtsParentChildren getRelationInfo(Integer studentUuid, String relationType) {
        Example example = new Example(KtsParentChildren.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("childrenUuid", studentUuid);
        criteria.andEqualTo("type", relationType);
        Page<KtsParentChildren> page = PageHelper.startPage(1, 1);
        List<KtsParentChildren> ktsParentChildrenList = ktsParentChildrenMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsParentChildrenList)) {
            return null;
        }
        KtsParentChildren ktsParentChildren = ktsParentChildrenList.get(0);
        return ktsParentChildren;
    }

    /**
     * 填充office信息
     *
     * @param ktsUserData
     * @param studentAddParam
     */
    private void fillOfficeInfo(KtsUserData ktsUserData, ParentAddParam studentAddParam) {
        ParentStudentInfo studentInfo = studentAddParam.getStudentInfo();
        Integer schools = studentInfo.getOfficeGradeClass().getSchools();
        ktsUserData.setOfficeId(schools);
        //todo: 依赖组织架构
        ktsOfficeComponent.fillRegionName(schools, ktsUserData);
    }

    /**
     * 填充地区信息
     *
     * @param ktsUserData
     * @param parentBaseParam
     */
    private void fillRegionInfo(KtsUserData ktsUserData, ParentBaseParam parentBaseParam) {
        List<Integer> regionCodes = parentBaseParam.getRegionCodes();
        if (CollectionUtils.isEmpty(regionCodes)) {
            return;
        }
        String regionTreeName = StringUtils.join(regionCodes, ",");
        Integer firstCode = regionCodes.get(0);
        ktsUserData.setRegionCode(firstCode);
        ktsUserData.setRegionTreePath(regionTreeName);
        //todo: 依赖字典服务 根据code获得信息即可，取数据的tree_name字段
        ktsRegionComponent.fillRegionName(firstCode, ktsUserData);
        //  ktsUserData.setRegionTreeName("北京市|市辖区|东城区");
    }

    /**
     * 搜索
     *
     * @param searchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<ParentSearchResultDto>> search(ParentSearchParam searchParam) {
        searchParam.setSource(KtsSourceEnum.PARENT.getName());
        searchParam.genRegionTreePath();
        // 关键字
        String keyword = searchParam.getKeyword();

        //学校
        Integer schools = searchParam.getSchools();
        Page<Object> page = PageHelper.startPage(searchParam.getPageNum(), searchParam.getPageSize(),"uuid desc");
        List<PersonalSearchBaseResultDto> searchList=new ArrayList<>();
        // 区域查询、无参数查询, 只查询 user_data表
        if (Commons.isAllEmpty(keyword, schools)) {
            searchList = ktsBackendUserSearchMapper.searchBaseUserDataWithUsers(searchParam);
        }else{
            searchList=ktsBackendUserSearchMapper.searchParentBaseDataWithUsers(searchParam);
        }
        /*
        else if (Commons.isAllNotEmpty(keyword, schools)) {
            searchList=ktsBackendUserSearchMapper.searchParentBaseDataWithUsers(searchParam);
            //都不为空 所有业务表均需要关联查询
            // kts_has_depts  kts_depts  kts_user_data  kts_parent_children
        } else if (Objects.nonNull(schools)) {
            // 班级查询 user_data  kts_has_depts  kts_depts  kts_user_data  kts_parent_children
            searchList=ktsBackendUserSearchMapper.searchParentBaseDataWithUsers(searchParam);
        } else if (Objects.nonNull(keyword)) {
            //关键字查询  user_data  users  parent_children
            searchList=ktsBackendUserSearchMapper.searchParentBaseDataWithUsers(searchParam);
        }
        */

        if (CollectionUtils.isEmpty(searchList)) {
            PageResult<ParentSearchResultDto>  emptyResult = new PageResult<>();
            return BaseResponse.success(emptyResult);
        }
        int size = searchList.size();
        List<Integer> parentIdList = searchList.stream().map(PersonalSearchBaseResultDto::getUuid).collect(Collectors.toList());
        List<ParentSearchResultDto> parentList = new ArrayList<>(size);
        LinkedHashMap<Integer, KtsParentChildren> relationByParentUuids = getRelationByParentUuids(parentIdList);
        Map<Integer, StudentSearchResultDto> studentsMap = new HashMap<>();

        // 根据关系数据，批量获得学生信息
        if (MapUtils.isNotEmpty(relationByParentUuids)) {
            List<Integer> uuidListOfStudent = relationByParentUuids.values().stream().map(KtsParentChildren::getChildrenUuid).collect(Collectors.toList());
            studentsMap = getStudentsByStuUUid(uuidListOfStudent);
        }

        for (PersonalSearchBaseResultDto personalSearchBaseResultDto : searchList) {
            Integer uuid = personalSearchBaseResultDto.getUuid();
            KtsParentChildren ktsParentChildren = relationByParentUuids.get(uuid);
            StudentSearchResultDto  student=null;
            String relation="";
            if (ktsParentChildren != null) {
                Integer childrenUuid = ktsParentChildren.getChildrenUuid();
                 student = studentsMap.get(childrenUuid);
                 relation = ktsParentChildren.getType();
            }
            ParentSearchResultDto parentSearchResultDto = createParentSearchResultDto(personalSearchBaseResultDto, student,relation);
            parentList.add(parentSearchResultDto);
        }

        PageResult<ParentSearchResultDto> result = new PageResult<>();
        result.setTotal(page.getTotal());

        result.setPageDataList(parentList);
        return BaseResponse.success(result);

    }

    /**
     * 获得学生信息
     * @param uuidListOfStudent
     * @return
     */
    private Map<Integer, StudentSearchResultDto> getStudentsByStuUUid(List<Integer> uuidListOfStudent) {
        List<StudentSearchResultDto> studentList = backendStudentService.getStudentListByUuids(uuidListOfStudent);
        if (CollectionUtils.isEmpty(studentList)) {
            return new HashMap<>();
        }
        Map<Integer, StudentSearchResultDto> studentsMap = studentList.stream().collect(Collectors.toMap(StudentSearchResultDto::getUuid, Function.identity(), (o, n) -> o));
        return studentsMap;
    }

    private ParentSearchResultDto createParentSearchResultDto(PersonalSearchBaseResultDto personalSearchBaseResultDto, StudentSearchResultDto studentSearchResultDto,String relation){
        ParentSearchResultDto parentSearchResultDto = new ParentSearchResultDto();
        parentSearchResultDto.setStudentInfo(studentSearchResultDto);
        parentSearchResultDto.setRelation(relation);
        parentSearchResultDto.setUuid(personalSearchBaseResultDto.getUuid());
        parentSearchResultDto.setReadName(personalSearchBaseResultDto.getReadName());
        parentSearchResultDto.setPhone(personalSearchBaseResultDto.getPhone());
        parentSearchResultDto.setIdCard(personalSearchBaseResultDto.getIdCard());
        parentSearchResultDto.setRegionTreeName(personalSearchBaseResultDto.getRegionTreeName());
        parentSearchResultDto.setRemark(personalSearchBaseResultDto.getRemark());
        parentSearchResultDto.setStatus(personalSearchBaseResultDto.getStatus());
        return parentSearchResultDto;
    }

    /**
     * 构建家长详情实体数据
     *
     * @param parentUserData  家长UserData
     * @param parentUsers     家长User
     * @param relation        家长和学生关系名称
     * @param studentDetailVo 学生信息
     * @return
     */
    private ParentDetailVo createParentDetailVo(KtsUserData parentUserData, KtsUsers parentUsers, String relation, StudentDetailVo studentDetailVo) {

        ParentStudentInfoVo parentStudentInfoVo = new ParentStudentInfoVo();
        // 学生信息
        if (Objects.nonNull(studentDetailVo)) {
            parentStudentInfoVo.setStudentRealName(studentDetailVo.getRealName());
            parentStudentInfoVo.setStudentNo(studentDetailVo.getStudentNo());
            parentStudentInfoVo.setStudentIdCard(studentDetailVo.getIdCard());
            parentStudentInfoVo.setOfficeGradeClass(studentDetailVo.getOfficeGradeClass());
        }

        ParentDetailVo parentDetailVo = new ParentDetailVo();

        parentDetailVo.setUuid(parentUserData.getUuid());
        parentDetailVo.setRealName(parentUserData.getRealname());
        parentDetailVo.setPhone(parentUsers.getPhone());
        parentDetailVo.setIdCard(parentUserData.getIdcard());
        parentDetailVo.setBirthday(parentUserData.getBirthday());

        parentDetailVo.setAvatar(parentUserData.getAvatar());
        parentDetailVo.setRelation(relation);
        parentDetailVo.setStudentInfo(parentStudentInfoVo);

        String regionTreePath = parentUserData.getRegionTreePath();
        if (StringUtils.isNotBlank(regionTreePath)) {
            List<Integer> regionCodes = Arrays.stream(regionTreePath.split(",")).map(NumberUtils::toInt).collect(Collectors.toList());
            parentDetailVo.setRegionCodes(regionCodes);
        }

        return parentDetailVo;
    }

    /**
     * 查询详情
     *
     * @param parentUuid
     * @return
     */
    @Override
    public BaseResponse<ParentDetailVo> getDetail(Integer parentUuid) {
        final String methodName = "根据家长的uuid查询详情";
        log.info("[{}] [请求参数] [parentUuid:{}]", methodName, parentUuid);
        KtsUserData ktsUserData = userDataService.getUserDataByUuid(parentUuid);
        if (Objects.isNull(ktsUserData)) {
            String warnMsg = "未找到uuid数据";
            log.warn("[{}] [结束] [{}] [parentUuid:{}]", methodName, warnMsg, parentUuid);
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warnMsg);
        }

        Integer userId = ktsUserData.getUserId();
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        if (Objects.isNull(ktsUsers)) {
            String warnMsg = "未找到users信息";
            log.warn("[{}] [结束] [{}] [parentUuid:{}]", methodName, warnMsg, parentUuid);
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warnMsg);
        }
//user表 手机号
        // relation关系
        KtsParentChildren ktsParentChildren = getRelationByParentUuid(parentUuid);

        if (Objects.isNull(ktsParentChildren)) {
            String warnMsg = "未获得家长关系数据";
            log.warn("[{}] [结束] [{}] [parentUuid:{}]", methodName, warnMsg, parentUuid);
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warnMsg);
        }
        String relation = ktsParentChildren.getType();
        Integer childrenUuid = ktsParentChildren.getChildrenUuid();
//学生信息
        BaseResponse<StudentDetailVo> studentDetailVoBaseResponse = backendStudentService.getDetail(childrenUuid);
        StudentDetailVo studentDetailVo = studentDetailVoBaseResponse.getData();
        ParentDetailVo parentDetailVo = createParentDetailVo(ktsUserData, ktsUsers, relation, studentDetailVo);
        log.info("[{}] [完成] [parentUuid:{}] [parentDetailVo:{}]", methodName, parentUuid, JSONUtil.toJsonStr(parentDetailVo));
        return BaseResponse.success(parentDetailVo);
    }

    /**
     * 通过家长的uud获得，家长和学生的关联关系信息
     *
     * @param parentUuid
     * @return
     */
    private KtsParentChildren getRelationByParentUuid(Integer parentUuid) {
        Example example = new Example(KtsParentChildren.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("parentUuid", parentUuid);
        PageHelper.startPage(1, 1);
        List<KtsParentChildren> ktsParentChildrenList = ktsParentChildrenMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsParentChildrenList)) {
            return null;
        }
        KtsParentChildren ktsParentChildren = ktsParentChildrenList.get(0);
        return ktsParentChildren;
    }

    /**
     * 根据家长角色的uud集合批量获得 家长与学生的关联关系
     * @param parentUuids
     * @return key: 家长uuid
     */
    private LinkedHashMap<Integer,KtsParentChildren> getRelationByParentUuids(Collection<Integer> parentUuids) {
        Example example = new Example(KtsParentChildren.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("parentUuid", parentUuids);
        List<KtsParentChildren> ktsParentChildrenList = ktsParentChildrenMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(ktsParentChildrenList)) {
            return new LinkedHashMap<>();
        }
        LinkedHashMap linkedHashMap = ktsParentChildrenList.stream().collect(Collectors.toMap(KtsParentChildren::getParentUuid, Function.identity(), (o, n) -> o, LinkedHashMap::new));
        return linkedHashMap;
    }

    private BaseResponse<Boolean> checkPhone(ParentUpdateParam updateParam) {
        final String methodName = "家长管理更新手机号检查";
        Integer uuid = updateParam.getUuid();
        String phoneParam = updateParam.getPhone();
        KtsUserData userData = userDataService.getUserDataByUuid(uuid);
        if (Objects.isNull(userData)) {
            String warn = "未找到家长id对应的信息";
            log.warn("[{}] [结束] [{}] [updateParam:{}]", methodName, JSONUtil.toJsonStr(updateParam));

            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warn);
        }
        Integer userId = userData.getUserId();
        KtsUsers ktsUsers = ktsUserService.getUserById(userId);
        String phone = ktsUsers.getPhone();
        // 更新后的手机号与原手机号不一致
        if (phone != null && !phone.equals(phoneParam)) {
            KtsUsers usersForPhone = ktsUserService.getUsersByPhone(phoneParam);
            if (Objects.nonNull(usersForPhone)) {
                String existPhone = usersForPhone.getPhone();
                if (existPhone.equals(phoneParam)) {
                    String warn = "手机号已存在";
                    log.warn("[{}] [结束] [{}] [updateParam:{}]", methodName, JSONUtil.toJsonStr(updateParam));
                    return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(), warn);
                }
            }
        }
        return BaseResponse.success(true);
    }

    /**
     * 修改
     *
     * @param updateParam
     * @return
     */
    @Override
    @KtsTransactional
    public BaseResponse<Boolean> editDetail(ParentUpdateParam updateParam) {
        final String methodName = "家长管理更新操作";
        // 更新后的手机号与原手机号不一致
        BaseResponse<Boolean> checkResult = checkPhone(updateParam);
        if (!CodeConsEnum.SUCCESS_CODE.getCode().equals(checkResult.getCode())) {
            return checkResult;
        }
        //更新 user和 userData表
        updateUserDataInfo(updateParam);
        return BaseResponse.success(true);
    }

    /**
     * <pre>
     *     更新家长基本信息
     *     姓名、身份证号、出生日期、区域、头像
     * </pre>
     *
     * @param parentUpdateParam
     */
    private void updateUserDataInfo(ParentUpdateParam parentUpdateParam) {
        Integer uuid = parentUpdateParam.getUuid();
        String phone = parentUpdateParam.getPhone();
        KtsUserData updateData = new KtsUserData();
        EntityUtil.setEntityUpdateDate(updateData);
        updateData.setUuid(uuid);
        updateData.setRealname(parentUpdateParam.getRealName());
        updateData.setAvatar(parentUpdateParam.getAvatar());
        updateData.setBirthday(parentUpdateParam.getBirthday());

        updateData.setIdcard(parentUpdateParam.getIdCard());
        fillRegionInfo(updateData, parentUpdateParam);
        int i = ktsUserDataMapper.updateByPrimaryKeySelective(updateData);
        KtsUserData ktsUserData = userDataService.getUserDataByUuid(uuid);
        Integer userId = ktsUserData.getUserId();
        ktsUserService.updateUserPhoneByUserId(userId,phone);
    }

    /**
     * 设置状态-激活
     *
     * @param uuid
     * @return
     */
    @Override
    public BaseResponse<Boolean> editStatusEnabled(Integer uuid) {
        return userDataService.editStatus(uuid, true);
    }

    /**
     * 设置状态-冻结
     *
     * @param uuid
     * @return
     */
    @Override
    public BaseResponse<Boolean> editStatusDisabled(Integer uuid) {
        return userDataService.editStatus(uuid, false);
    }
}
