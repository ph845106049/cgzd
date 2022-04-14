package com.cgzd.common.account.dto.kts.backend.user;

/**
 * @author wangnan
 * @create 2022/3/8
 */
public interface FillPersonalSchoolAboutName {
    /**
     * userData的主键Id
     * @return
     */
    Integer getUuid();

    /**
     * 获得学校id
     * @return
     */
    Integer  getSchoolsId();
    void setSchoolsName(String schoolsName);
    void setGradesName(String gradesName);
    void setClassesName(String classesName);
    void setRemark(String remark);
}
