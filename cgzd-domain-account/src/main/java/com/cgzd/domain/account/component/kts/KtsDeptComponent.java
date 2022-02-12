package com.cgzd.domain.account.component.kts;

import cn.hutool.core.collection.CollectionUtil;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/2/11
 */
@Slf4j
@Component
public class KtsDeptComponent {
    public static final String TYPE_CLASS="class";
    public static final String TYPE_GRADE="grade";


    public static class DeptInfoSearcher {
        private Map<String, Map<String, DeptInfoDto>> gradeWithClassMap = new LinkedHashMap<>();
        private Map<String, DeptInfoDto> gradeMap = new LinkedHashMap<>();
        /**
         * 添加年级与班级的映射
         * @param grade
         * @param classes
         */
        private void addGradeWithClass(DeptInfoDto grade, DeptInfoDto classes) {
            String gradeType = grade.getType();
            String gradeName = grade.getName();

            String className = classes.getName();
            String classesType = classes.getType();

            if (TYPE_GRADE.equals(gradeType) && TYPE_CLASS.equals(classesType)) {

                gradeMap.put(gradeName, grade);

                Map<String, DeptInfoDto> classMapInfo = gradeWithClassMap.get(gradeName);
                if (classMapInfo == null) {
                    classMapInfo = new LinkedHashMap<>();
                    gradeWithClassMap.put(gradeName, classMapInfo);
                }
                classMapInfo.put(className, classes);
            }
        }

        /**
         * 根据年级和班级名称获得班级信息
         * @param gradeName
         * @param className
         * @return
         */
        public DeptInfoDto getClassesByGradeNameAndClassName(String gradeName,String className){
            Map<String, DeptInfoDto> classMapInfo = gradeWithClassMap.get(StringUtils.trim(gradeName));
            if (MapUtils.isEmpty(classMapInfo)) {
                return null;
            }
            DeptInfoDto classDept = classMapInfo.get(StringUtils.trim(className));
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
            Map<String, DeptInfoDto> classMapInfo = gradeWithClassMap.get(StringUtils.trim(gradeName));
            if (MapUtils.isEmpty(classMapInfo)) {
                return null;
            }
            return classMapInfo.values().stream().collect(Collectors.toList());
        }
    }



    public List<DeptInfoDto> getDeptInfoByIds(Collection<Integer> deptIds) {
        if (CollectionUtil.isEmpty(deptIds)) {
            return new ArrayList<>();
        }
        List<Integer> ids = deptIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //todo: 模拟数据
        List<DeptInfoDto> infoDtos = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            int id = ids.get(i);
            DeptInfoDto deptInfoDto = new DeptInfoDto();
            deptInfoDto.setId(id);
            deptInfoDto.setName(String.format("dept-name-mock-%s",id));
            deptInfoDto.setNameAlias(String.format("dept-nameAlias-mock-%s",id));
            deptInfoDto.setType(TYPE_CLASS);
            if (i % 2 == 0) {
                deptInfoDto.setType(TYPE_GRADE);
            }
            infoDtos.add(deptInfoDto);
        }

        return infoDtos;
    }

    public  Map<Integer, DeptInfoDto> getDeptInfoMapByIds(Collection<Integer> deptIds) {
        List<DeptInfoDto> officeInfoByIds = getDeptInfoByIds(deptIds);
        Map<Integer, DeptInfoDto> map = officeInfoByIds.stream().collect(Collectors.toMap(DeptInfoDto::getId, Function.identity(), (o, n) -> o));
        return map;
    }
    private DeptInfoDto createMockGrade(Integer gradeId,String gradeName){
        List<DeptInfoDto> classList=new ArrayList<>(10);
        DeptInfoDto mockGrader = new DeptInfoDto();
        mockGrader.setId(gradeId);
        mockGrader.setName(String.format("mock-%s",gradeName));
        mockGrader.setType(TYPE_GRADE);
        mockGrader.setNameAlias("");
        mockGrader.setChilder(classList);
        for (int i = 0; i < 10; i++) {
            DeptInfoDto classes = new DeptInfoDto();
            classes.setId(gradeId+i);
            classes.setName(String.format("mock-%s班",classes.getId()));
            classes.setType(TYPE_CLASS);
            classes.setNameAlias("");
            classList.add(classes);
        }
        return mockGrader;
    }

    public List<DeptInfoDto> getGraderWithClassBySchoolId(Integer schoolId) {
        DeptInfoDto mockGrade1 = createMockGrade(100, "一年级");
        DeptInfoDto mockGrade2 = createMockGrade(200, "二年级");
        return Lists.newArrayList(mockGrade1, mockGrade2);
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
}
