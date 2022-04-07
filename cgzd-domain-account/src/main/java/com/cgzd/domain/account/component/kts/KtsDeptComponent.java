package com.cgzd.domain.account.component.kts;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import com.cgzd.common.account.dto.kts.backend.office.OfficeInfoDto;
import com.cgzd.common.account.dto.kts.backend.user.FillPersonalSchoolAboutName;
import com.cgzd.domain.account.entity.kts.KtsDepts;
import com.cgzd.domain.account.entity.kts.KtsHasDepts;
import com.cgzd.domain.account.mapper.kts.KtsDeptsMapper;
import com.cgzd.domain.account.mapper.kts.KtsHasDeptsMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/2/11
 */
@Slf4j
@Component
public class KtsDeptComponent {
    public static final String TYPE_CLASS="class";
    public static final String TYPE_GRADE="grade";



    @Resource
    private KtsHasDeptsMapper ktsHasDeptsMapper;
    @Resource
    private KtsDeptsMapper ktsDeptsMapper;

    @Resource
    private KtsOfficeComponent ktsOfficeComponent;
    public static class DeptInfoSearcher {
        private Map<String, Map<String, DeptInfoDto>> gradeNameWithClassMap = new LinkedHashMap<>();
        private Map<String, DeptInfoDto> gradeMap = new LinkedHashMap<>();
        private Map<Integer, DeptInfoDto> gradeIdMap = new LinkedHashMap<>();
        private Map<Integer, Map<Integer, DeptInfoDto>> gradeIdWithClassIdMap = new LinkedHashMap<>();
        /**
         * 添加年级与班级的映射
         * @param grade
         * @param classes
         */
        private void addGradeWithClass(DeptInfoDto grade, DeptInfoDto classes) {
            Integer gradeId = grade.getId();
            String gradeType = grade.getType();
            String gradeName = grade.getName();

            Integer classesId = classes.getId();
            String className = classes.getName();
            String classesType = classes.getType();

            if (TYPE_GRADE.equals(gradeType) && TYPE_CLASS.equals(classesType)) {

                gradeMap.put(gradeName, grade);
                gradeIdMap.put(gradeId,grade);

                Map<String, DeptInfoDto> classMapInfo = gradeNameWithClassMap.computeIfAbsent(gradeName, k -> new LinkedHashMap<>());
                classMapInfo.put(className, classes);

                // 通过年级id，关联班级
                Map<Integer, DeptInfoDto> classMapInfoOfGradeId = gradeIdWithClassIdMap.computeIfAbsent(gradeId, k -> new LinkedHashMap<>());
                classMapInfoOfGradeId.put(classesId, classes);

            }
        }

        /**
         * 根据年级和班级名称获得班级信息
         * @param gradeName
         * @param className
         * @return
         */
        public DeptInfoDto getClassesByGradeNameAndClassName(String gradeName,String className){
            Map<String, DeptInfoDto> classMapInfo = gradeNameWithClassMap.get(StringUtils.trim(gradeName));
            if (MapUtils.isEmpty(classMapInfo)) {
                return null;
            }
            DeptInfoDto classDept = classMapInfo.get(StringUtils.trim(className));
            return classDept;
        }

        /**
         * 通过年级id和班级id获得班级信息
         * @param gradeId
         * @param classId
         * @return
         */
        public DeptInfoDto getClassesByGradeIdAndClassId(Integer gradeId,Integer classId){
            Map<Integer, DeptInfoDto> classMapInfo = gradeIdWithClassIdMap.get(gradeId);
            if (MapUtils.isEmpty(classMapInfo)) {
                return null;
            }
            DeptInfoDto classDept = classMapInfo.get(classId);
            return classDept;
        }

        /**
         * 根据年级名称,获得对应的班级信息
         * @param gradeName
         * @return
         */
        public DeptInfoDto getGradeByGradeName(String gradeName) {
            DeptInfoDto gradeDept = gradeMap.get(StringUtils.trim(gradeName));
            return gradeDept;
        }

        /**
         * 根据年级名称获得班级列表
         * @param gradeName
         * @return
         */
        public List<DeptInfoDto> getClassesListByGradeName(String gradeName) {
            Map<String, DeptInfoDto> classMapInfo = gradeNameWithClassMap.get(StringUtils.trim(gradeName));
            if (MapUtils.isEmpty(classMapInfo)) {
                return null;
            }
            return classMapInfo.values().stream().collect(Collectors.toList());
        }

        public List<DeptInfoDto> getClassesListByGradeId(Integer gradeId) {
            Map<Integer, DeptInfoDto> classMapInfo = gradeIdWithClassIdMap.get(gradeId);
            if (MapUtils.isEmpty(classMapInfo)) {
                return null;
            }
            return classMapInfo.values().stream().collect(Collectors.toList());
        }

    }

    public List<DeptInfoDto> getDeptInfoByIds(Collection<Integer> deptIds) {
         final String methodName = "根据id批量获年级班级信息";
        if (CollectionUtil.isEmpty(deptIds)) {
               log.warn("[{}] [结束] [参数为空]", methodName);
            return new ArrayList<>();
        }
        try {
            List<Integer> ids = deptIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(ids)) {
                log.warn("[{}] [结束] [有效参数为空]  [deptIds:{}] [ids:{}]",
                        methodName,  JSONUtil.toJsonStr(deptIds),JSONUtil.toJsonStr(ids));
                return new ArrayList<>();
            }
            Example example = new Example(KtsDepts.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andIn("id",ids);
            List<KtsDepts> ktsDepts = ktsDeptsMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(ktsDepts)) {
                log.warn("[{}] [结束] [查询结果为空]  [deptIds:{}]",
                        methodName,  JSONUtil.toJsonStr(deptIds));
                return new ArrayList<>();
            }
            List<DeptInfoDto> infoDtos = new ArrayList<>(ktsDepts.size());
            ktsDepts.forEach(item->{
                DeptInfoDto deptInfoDto = new DeptInfoDto();
                fillDeptInfoDtoFiled(deptInfoDto,item);
                infoDtos.add(deptInfoDto);
            });
               log.info("[{}] [完成] [deptIds:{}] [infoDtos:{}]", methodName,deptIds,JSONUtil.toJsonStr(infoDtos));
            return infoDtos;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [deptIds:%s]", methodName,JSONUtil.toJsonStr(deptIds));
            log.error(errorMsg, e);
        }

        return new ArrayList<>();
    }

    public  Map<Integer, DeptInfoDto> getDeptInfoMapByIds(Collection<Integer> deptIds) {
        List<DeptInfoDto> officeInfoByIds = getDeptInfoByIds(deptIds);
        Map<Integer, DeptInfoDto> map = officeInfoByIds.stream().collect(Collectors.toMap(DeptInfoDto::getId, Function.identity(), (o, n) -> o));
        return map;
    }



    private List<DeptInfoDto> convertDeptInfoDto(List<KtsDepts> ktsDepts) {
        if (CollectionUtils.isEmpty(ktsDepts)) {
            return new ArrayList<>();
        }
        Map<Integer, DeptInfoDto> deptInfoDtoMap = new HashMap<>();
        Map<Integer, KtsDepts> mapping = ktsDepts.stream().collect(Collectors.toMap(KtsDepts::getId, Function.identity(), (o, n) -> o));
        Set<Map.Entry<Integer, KtsDepts>> entries = mapping.entrySet();
        for (Map.Entry<Integer, KtsDepts> entry : entries) {
            Integer detpId = entry.getKey();
            KtsDepts dept = entry.getValue();
            DeptInfoDto infoDto = convertDeptInfoDto(dept);
            Integer pid = dept.getPid().intValue();
                DeptInfoDto deptInfoDto = deptInfoDtoMap.get(detpId);
                if (deptInfoDto == null) {
                    deptInfoDto = convertDeptInfoDto(dept);
                    deptInfoDtoMap.put(detpId, deptInfoDto);
                }
                //字段填充
                fillDeptInfoDtoFiled(deptInfoDto,dept);

            //有pid
            if (pid != 0) {
                DeptInfoDto parent = deptInfoDtoMap.get(pid.intValue());
                if (parent == null) {
                    parent = new DeptInfoDto();
                    deptInfoDtoMap.put(pid.intValue(), parent);
                }
                parent.getChilder().add(infoDto);
            }
        }
        return new ArrayList<>(deptInfoDtoMap.values());
    }

    private DeptInfoDto convertDeptInfoDto(KtsDepts dept) {
        DeptInfoDto deptInfoDto = new DeptInfoDto();
        fillDeptInfoDtoFiled(deptInfoDto,dept);
        return deptInfoDto;
    }
    private void fillDeptInfoDtoFiled(DeptInfoDto deptInfoDto, KtsDepts dept){
        deptInfoDto.setId(dept.getId());
        deptInfoDto.setName(dept.getName());
        deptInfoDto.setType(dept.getType());
        deptInfoDto.setNameAlias(dept.getNameAlias());
        deptInfoDto.setOfficeTreePath(dept.getOfficeTreePath());
        deptInfoDto.setPid(dept.getPid().intValue());
        deptInfoDto.setOfficeId(dept.getOfficeId().intValue());
    }
    public List<DeptInfoDto> getGraderWithClassBySchoolId(Integer schoolId) {
        Example example = new Example(KtsDepts.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("officeId",schoolId);
        List<KtsDepts> ktsDepts = ktsDeptsMapper.selectByExample(example);
        List<DeptInfoDto> deptInfoDtos = convertDeptInfoDto(ktsDepts);

        return deptInfoDtos;
    }

    /**
     * 获得学校下年级和班级信息
     * @param schoolId
     * @return
     */
    public DeptInfoSearcher genDeptInfoSearcherGraderWithClassBySchoolId(Integer schoolId) {
        List<DeptInfoDto> deptInfoDtos = getGraderWithClassBySchoolId(schoolId);
        DeptInfoSearcher deptInfoSearcher = new DeptInfoSearcher();
        for (DeptInfoDto graderDept : deptInfoDtos) {
            List<DeptInfoDto> classList = graderDept.getChilder();
            classList.forEach(classDept->{
                deptInfoSearcher.addGradeWithClass(graderDept,classDept);
            });
        }
        return deptInfoSearcher;
    }

    // 获得班级id、年级id
    private List<KtsHasDepts> getDepListForClassWithGrade(Collection<Integer> uuidIds) {
        if (CollectionUtils.isEmpty(uuidIds)) {
            return new ArrayList<>();
        }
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
     * 填充学校相关信息
     * 包括： 学校名称、年级名称、班级名称
     * @param searchDataList
     */
    public void fillPersonalSchoolAboutName(List<? extends FillPersonalSchoolAboutName> searchDataList) {
        if (CollectionUtils.isEmpty(searchDataList)) {
            return;
        }
            List<Integer> shcoolIds = searchDataList.stream().map(FillPersonalSchoolAboutName::getSchoolsId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            List<Integer> uuidList = searchDataList.stream().map(FillPersonalSchoolAboutName::getUuid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            //班级id、年级id  has_dept
            List<KtsHasDepts> depListForClassWithGrade = getDepListForClassWithGrade(uuidList);
            if (CollectionUtils.isNotEmpty(depListForClassWithGrade)) {
                List<Integer> deptIdList = depListForClassWithGrade.stream().map(KtsHasDepts::getDeptId).distinct().collect(Collectors.toList());
                Map<Long, List<KtsHasDepts>> modelIdGroup = depListForClassWithGrade.stream().collect(Collectors.groupingBy(KtsHasDepts::getModelId));
                Map<Integer, DeptInfoDto> deptInfoDtoMap = getDeptInfoMapByIds(deptIdList);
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

    public boolean isGrade(DeptInfoDto deptInfoDto){
        if (Objects.isNull(deptInfoDto)) {
            return false;
        }
        return TYPE_GRADE.equals(deptInfoDto.getType());
    }

    public boolean isClass(DeptInfoDto deptInfoDto){
        if (Objects.isNull(deptInfoDto)) {
            return false;
        }
        return TYPE_CLASS.equals(deptInfoDto.getType());
    }
}
