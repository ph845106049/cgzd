package com.cgzd.domain.account.service.impl.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.account.dto.kts.backend.user.SearchBaseParam;
import com.cgzd.common.account.enums.kts.KtsDeptModelTypeEnum;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsOfficeComponent;
import com.cgzd.domain.account.config.datesource.KtsTransactional;
import com.cgzd.domain.account.entity.kts.KtsHasDepts;
import com.cgzd.domain.account.entity.kts.KtsUserData;
import com.cgzd.domain.account.entity.kts.KtsUserEdu;
import com.cgzd.domain.account.entity.kts.KtsUsers;
import com.cgzd.domain.account.exception.KtsRepeatException;
import com.cgzd.domain.account.mapper.kts.KtsHasDeptsMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserDataMapper;
import com.cgzd.domain.account.mapper.kts.KtsUserEduMapper;
import com.cgzd.domain.account.mapper.kts.KtsUsersMapper;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserDataService;
import com.cgzd.domain.account.service.kts.backend.user.KtsUserService;
import com.cgzd.domain.account.util.BCryptUtils;
import com.cgzd.domain.account.util.EntityUtil;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author wangnan
 * @create 2022/3/24
 */
public class BackendUserSupport {
    Logger log = LoggerFactory.getLogger(this.getClass());
    @Resource
    protected KtsUsersMapper ktsUsersMapper;
    @Resource
    protected KtsUserDataMapper ktsUserDataMapper;
    @Resource
    protected KtsUserService ktsUserService;
    @Resource
    protected KtsUserDataService userDataService;
    @Resource
    protected KtsUserEduMapper ktsUserEduMapper;
    @Resource
    protected KtsOfficeComponent ktsOfficeComponent;
    @Resource
    protected KtsHasDeptsMapper ktsHasDeptsMapper;

    /**
     * 判断手机号是否存在
     *
     * @param uuid
     * @param phone
     * @return
     */
    public boolean existPhone(Integer uuid, String phone) {

        if (phone == null) {
            return false;
        }
        List<KtsUsers> userListOfPhone = ktsUserService.getUsersListByPhone(Lists.newArrayList(phone));
        if (CollectionUtils.isEmpty(userListOfPhone)) {
            return false;
        }
        KtsUsers ktsUsersOfPhone = userListOfPhone.get(0);
        Integer usersIdOfPhone = ktsUsersOfPhone.getId();

        KtsUserData ktsUserData = userDataService.getUserDataByUserIdWithSource(uuid);
        Integer userIdOfUserData = ktsUserData.getUserId();
        if (usersIdOfPhone.equals(userIdOfUserData)) {
            return false;
        }
        return true;
    }

    /**
     * @param phone
     * @param fetchExist
     * @return fetchExist为true时，数据存在直接返回对应id，fetchExist为false时，已存在直接抛异常
     */
    public KtsUsers createUserForUserData(String phone, boolean fetchExist) {
        KtsUsers usersByPhone = ktsUserService.getUsersByPhone(phone);

        if (usersByPhone != null) {
            if (fetchExist) {
                return usersByPhone;
            } else {
                //异常
                KtsRepeatException e = new KtsRepeatException("手机号已存在");
                e.setExtMsg(phone);
                throw e;
            }
        }

        KtsUsers ktsUsers = new KtsUsers();
        ktsUsers.setPhone(phone);
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        Integer id = ktsUsers.getId();
        return ktsUsers;
    }


    /**
     * 判断当前source下userid是否存在
     *
     * @param userId
     * @param source
     * @return true  存在
     */
    public boolean isExistUserDataByUserIdWithSource(Integer userId, String source) {
        KtsUserData userData = userDataService.getUserDataByUserIdWithSource(userId, source);
        return userData != null;
    }


    /**
     * 判断身份证是否已存在
     *
     * @return
     */
    protected boolean isIdCardRepeat(Integer userDataUuid, String idCard) {
        final String methodName = "判断用户份证是否已存在";
        KtsUserData userDataOfIdCard = userDataService.getUserDataBaseInfoByIdCard(idCard);
        Integer uuidOfIdCard = null;
        //存在
        if (userDataOfIdCard != null) {
            uuidOfIdCard = userDataOfIdCard.getUuid();
            //指定uuid
            if (userDataUuid != null) {
                if (uuidOfIdCard.intValue() != userDataUuid.intValue()) {
                    log.warn("[{}] [结束] [重复] [idCard:{}] [dataUUid:{}] [userDataUuid:{}]", methodName, idCard, uuidOfIdCard, userDataUuid);
                    return true;
                }
                log.warn("[{}] [完成] [不重复] [身份证号所属uuid与当前一致] [idCard:{}] [dataUUid:{}] [userDataUuid:{}]", methodName, idCard, uuidOfIdCard, userDataUuid);
                return false;
            }
            log.warn("[{}] [结束] [重复] [未匹配uuid] [idCard:{}] [dataUUid:{}] [userDataUuid:{}]", methodName, idCard, uuidOfIdCard, userDataUuid);
            return true;
        }
        log.info("[{}] [完成] [不重复] [idCard:{}] [dataUUid:{}] [userDataUuid:{}]", methodName, idCard, uuidOfIdCard, userDataUuid);
        return false;
    }

    /**
     * @param userDataId
     * @param userId
     * @param schoolDto
     */
    @KtsTransactional
    public void saveUserDataEdu(Integer userDataId, Integer userId, SchoolDto schoolDto) {
        final String methodName = "保存userDataEdu";
        log.info("[{}] [请求参数] [userDataId:{}] [userId:{}] [schoolDto:{}]", methodName, userDataId, userId, JSONUtil.toJsonStr(schoolDto));
        Example example = new Example(KtsUserEdu.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("uuid", userDataId);
        PageHelper.startPage(1, 1);
        Integer schools = schoolDto.getSchools();
        OfficeInfoDto infoDto = ktsOfficeComponent.getOfficeInfoById(schools);
        Integer bureauId = infoDto.getPid();
        List<KtsUserEdu> ktsUserEdus = ktsUserEduMapper.selectByExample(example);

        if (CollectionUtils.isNotEmpty(ktsUserEdus)) {
            KtsUserEdu ktsUserEdu = ktsUserEdus.get(0);
            //更新
            setUserEduInfo(ktsUserEdu, userDataId, userId, schoolDto, bureauId);
            EntityUtil.setEntityUpdateDate(ktsUserEdu);
            int i = ktsUserEduMapper.updateByPrimaryKeySelective(ktsUserEdu);
            log.info("[{}] [完成] [更新] [state:{}] [userDataId:{}] [userId:{}] [ktsUserEdu:{}] [schoolDto:{}]",
                    methodName, i, userDataId, userId, JSONUtil.toJsonStr(ktsUserEdu), JSONUtil.toJsonStr(schoolDto));
            return;
        }
        //新增
        KtsUserEdu ktsUserEdu = new KtsUserEdu();
        setUserEduInfo(ktsUserEdu, userDataId, userId, schoolDto, bureauId);
        EntityUtil.setEntityCreateUpdateDate(ktsUserEdu);
        int i = ktsUserEduMapper.insertSelective(ktsUserEdu);
        log.info("[{}] [完成] [添加] [state:{}] [userDataId:{}] [userId:{}] [ktsUserEdu:{}] [schoolDto:{}]",
                methodName, i, userDataId, userId, JSONUtil.toJsonStr(ktsUserEdu), JSONUtil.toJsonStr(schoolDto));
    }

    private void setUserEduInfo(KtsUserEdu ktsUserEdu, Integer userDataId, Integer userId, SchoolDto schoolDto, Integer bureauId) {
        ktsUserEdu.setBureauId(bureauId);
        ktsUserEdu.setUuid(userDataId);
        ktsUserEdu.setUserId(userId);
        ktsUserEdu.setBureauId(bureauId);
        ktsUserEdu.setSchoolId(schoolDto.getSchools());
        ktsUserEdu.setGradeId(schoolDto.getGrades() == null ? 0 : schoolDto.getGrades());
        ktsUserEdu.setClassId(schoolDto.getClasses() == null ? 0 : schoolDto.getClasses());
    }

    /**
     * 创建管理员账号
     * 会对手机号和登录名进行验证
     *
     * @param loginName
     * @param password
     * @param phone
     * @param sourceEnum
     * @param extMsg
     * @return
     */
    public KtsUsers createAdminUser(String loginName, String password, String phone, KtsSourceEnum sourceEnum, String extMsg) {
        final String methodName = "创建管理员账号";
        Integer userId=0;
        KtsUsers ktsUsers = ktsUserService.getUsersByPhone(phone);
        if (ktsUsers != null) {
            userId = ktsUsers.getId();
            List<KtsUserData> ktsUserDataList =  userDataService.getUserDataByUserIdWithSources(
                    userId,
                    Lists.newArrayList(KtsSourceEnum.PSY_TEACHER.getName(),
                    KtsSourceEnum.CONSULTANT.getName()
                    ));
            // 若可以查到数据说明已经指定的身份中存在此手机号
            if (CollectionUtils.isNotEmpty(ktsUserDataList)) {
                String errorMsg = sourceEnum.getDesc().concat("手机号已存在");
                KtsRepeatException e = new KtsRepeatException(errorMsg);
                e.setExtMsg(JSONUtil.toJsonStr(extMsg));
                throw e;
            }
        } else {
            //不存在 新建users对象
            ktsUsers = new KtsUsers();
            ktsUsers.setUsername(loginName);
        }
        //更新用户名
        BaseResponse<Boolean> baseResponse = ktsUserService.updateUserNameByUserId(userId, loginName);
        if (!Boolean.TRUE.equals(baseResponse.getData())) {
            String errorMsg = "登录名已存在";
            KtsRepeatException e = new KtsRepeatException(errorMsg);
            e.setExtMsg(JSONUtil.toJsonStr(extMsg));
            throw e;
        }
        ktsUsers.setPhone(phone);
        String hashpw = BCryptUtils.hashpw(password);
        ktsUsers.setPassword(hashpw);
        ktsUsers.setIsAdmin(true);
        //id不为空,更新操作
        if (Objects.nonNull(ktsUsers.getId())) {
            EntityUtil.setEntityUpdateDate(ktsUsers);
            int i = ktsUsersMapper.updateByPrimaryKeySelective(ktsUsers);
            log.info("[{}] [完成] [更新] [state:{}] [sourceEnum:{}] [ktsUsers:{}] [extMsg:{}]", methodName, i, sourceEnum.getName(), JSONUtil.toJsonStr(ktsUsers), extMsg);
            return ktsUsers;
        }
        //新增
        EntityUtil.setEntityCreateUpdateDate(ktsUsers);
        int i = ktsUsersMapper.insertSelective(ktsUsers);
        log.info("[{}] [完成] [新增] [state:{}] [sourceEnum:{}] [ktsUsers:{}] [extMsg:{}]", methodName, i, sourceEnum.getName(), JSONUtil.toJsonStr(ktsUsers), extMsg);
        return ktsUsers;
    }

    protected void setSearchTargetGradeOrClasses(SearchBaseParam searchBaseParam) {
        Integer gradeOrClass = null;
        Integer classes = searchBaseParam.getClasses();
        Integer grades = searchBaseParam.getGrades();
        if (Objects.nonNull(classes)) {
            gradeOrClass = classes;
        } else if (Objects.nonNull(grades)) {
            gradeOrClass = grades;
        }
        searchBaseParam.setGradeOrClass(gradeOrClass);
    }

    public void updateHasDepts(Integer uuid, SchoolDto officeGradeClass) {
         final String methodName = "编辑HahDepts信息";
        Example example = new Example(KtsHasDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria
                .andEqualTo("modelId", uuid)
                .andEqualTo("modelType", KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
        //删除已有的
        int i = ktsHasDeptsMapper.deleteByExample(example);
           log.info("[{}] [删除已有数据] [delState:{}] [uuid:{}] [officeGradeClass:{}]", methodName,i,uuid,JSONUtil.toJsonStr(officeGradeClass));
        createHasDepts(uuid, officeGradeClass);
    }

    public void createHasDepts(Integer userDataId, SchoolDto schoolDto) {
         final String methodName = "添加hasDepts";
        Integer classes = Optional.ofNullable(schoolDto.getClasses()).orElse(0);
        Integer grades =Optional.ofNullable( schoolDto.getGrades()).orElse(0);
        List<Integer> deptIds = Lists.newArrayList(classes, grades);
        for (Integer deptId : deptIds) {
            KtsHasDepts ktsHasDepts = new KtsHasDepts();
            ktsHasDepts.setDeptId(deptId);
            ktsHasDepts.setModelType(KtsDeptModelTypeEnum.APP_MODELS_USER_USERDATA.getName());
            ktsHasDepts.setModelId(userDataId.longValue());
               log.info("[{}] [参数] [ktsHasDepts:{}] [userDataId:{}]", methodName,JSONUtil.toJsonStr(ktsHasDepts),userDataId);
            int i = ktsHasDeptsMapper.insertSelective(ktsHasDepts);
            log.info("[{}] [完成] [参数] [state:{}] [ktsHasDepts:{}] [userDataId:{}]", methodName,i,JSONUtil.toJsonStr(ktsHasDepts),userDataId);
        }

    }
}
