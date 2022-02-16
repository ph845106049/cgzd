package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchResultDto;
import com.cgzd.common.account.dto.paging.PageResult;
import com.cgzd.common.account.enums.kts.KtsKinsfolkRelationEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.account.vo.kts.userdata.StudentDetailVo;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.RedisComponent;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.component.kts.KtsRegionComponent;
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
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wangnan
 * @create 2022/2/16
 */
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
    /**
     * 添加
     *
     * @param parentAddParam
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class)
    public BaseResponse<Boolean> add(ParentAddParam parentAddParam) {
         final String methodName = "添加家长";
        ParentStudentInfo studentInfo = parentAddParam.getStudentInfo();
        String phone = parentAddParam.getPhone();
        String relation = parentAddParam.getRelation();
        // 获得学生信息，判断是否存在
        Integer studentUuid = getStudentUuid(studentInfo);
        if (Objects.isNull(studentUuid)) {
            String warn = "学生信息未找到";
            log.warn("[{}] [结束] [{}] [parentAddParam:{}]", methodName, JSONUtil.toJsonStr(parentAddParam));
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(),warn);
        }
        // 判断学生是否绑定过当前家长关系
        KtsParentChildren relationInfo = getRelationInfo(studentUuid, relation);

        if (relationInfo != null) {
            String warn = "学生与家长关系已存在";
            log.warn("[{}] [结束] [{}] [parentAddParam:{}]", methodName, JSONUtil.toJsonStr(parentAddParam));
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(),warn);
        }

        // 检查家长手机号是否存在
        if (KtsKinsfolkRelationEnum.getByName(relation) == null) {
            String warn = "无效的关系值";
               log.warn("[{}] [结束] [{}] [parentAddParam:{}]", methodName, JSONUtil.toJsonStr(parentAddParam));
            return BaseResponse.error(CodeConsEnum.PARAMS_CODE.getCode(),warn);
        }
        // 创建user
        Integer userId = createUserByPhone(phone);

        // 创建userData
        Integer parentUuid = createUserDataForParent(parentAddParam, userId);
        // 创建学生与家长关联关系
        createRelationParentWithStudent(parentUuid,studentUuid,relation);
        return BaseResponse.success();
    }

    /**
     * 根据学生基本信息获得学生Id
     * @param studentInfo
     * @return
     */
    private Integer getStudentUuid(ParentStudentInfo studentInfo){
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
                       methodName,studentIdCard,source,studentRealName,studentNo);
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
                .andEqualTo("uuid",studentUuid)
                .andEqualTo("schoolId",schools)
                .andEqualTo("gradeId",grades)
                .andEqualTo("classId",classes);
        PageHelper.startPage(1, 1);
        List<KtsUserEdu> ktsUserEdus = ktsUserEduMapper.selectByExample(userEduExample);

        if (CollectionUtils.isEmpty(ktsUserEdus)) {
            log.warn("[{}] [结束] [没找到对应的userData信息] [studentUuid:{}] [schoolId:{}] [gradeId:{}] [classId:{}]",
                    methodName,studentUuid,schools,grades,classes);
            return null;
        }
           log.info("[{}] [完成] [studentUuid:{}] [studentInfo:{}]", methodName,studentUuid,JSONUtil.toJsonStr(studentInfo));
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
     *创建家长与学生关系
     *
     * @param parentUuid
     * @param studentUuid
     * @param relationType
     * @return
     */
    private Integer createRelationParentWithStudent(Integer parentUuid,Integer studentUuid,String relationType){
        KtsParentChildren ktsParentChildren = new KtsParentChildren();
        ktsParentChildren.setParentUuid(parentUuid);
        ktsParentChildren.setChildrenUuid(studentUuid);
        ktsParentChildren.setType(relationType);

        int i = ktsParentChildrenMapper.insertSelective(ktsParentChildren);
        return ktsParentChildren.getId();
    }

    /**
     * 获得学生的家长关系
     * @param studentUuid
     * @param relationType
     * @return
     */
    private KtsParentChildren getRelationInfo(Integer studentUuid,String relationType){
        Example example = new Example(KtsParentChildren.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("childrenUuid",studentUuid);
        criteria.andEqualTo("type",relationType);
        Page<KtsParentChildren> page = PageHelper.startPage(1, 1);
        List<KtsParentChildren> ktsParentChildrenList = ktsParentChildrenMapper.selectByExample(criteria);
        if (CollectionUtils.isEmpty(ktsParentChildrenList)) {
            return null;
        }
        KtsParentChildren ktsParentChildren = ktsParentChildrenList.get(0);
        return ktsParentChildren;
    }
    /**
     * 填充office信息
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
     * @param ktsUserData
     * @param parentAddParam
     */
    private void fillRegionInfo(KtsUserData ktsUserData, ParentAddParam parentAddParam) {
        List<Integer> regionCodes = parentAddParam.getRegionCodes();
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
     * @param studentSearchParam
     * @return
     */
    @Override
    public BaseResponse<PageResult<StudentSearchResultDto>> search(ParentAddParam studentSearchParam) {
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
        //user表 手机号
        //userdata
        // relation关系
        // edu 学生 学校信息
        // office 学校

        return null;
    }

    /**
     * 修改
     *
     * @param studentUpdateParam
     * @return
     */
    @Override
    public BaseResponse<Boolean> editDetail(ParentStudentInfo studentUpdateParam) {
        return null;
    }

    /**
     * 设置状态-激活
     *
     * @param uuid
     * @return
     */
    @Override
    public BaseResponse<Boolean> editStatusEnabled(Integer uuid) {
        return null;
    }

    /**
     * 设置状态-冻结
     *
     * @param uuid
     * @return
     */
    @Override
    public BaseResponse<Boolean> editStatusDisabled(Integer uuid) {
        return null;
    }
}
