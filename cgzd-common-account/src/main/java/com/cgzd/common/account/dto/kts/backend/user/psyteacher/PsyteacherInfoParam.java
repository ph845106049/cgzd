package com.cgzd.common.account.dto.kts.backend.user.psyteacher;

import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantBaseParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantTrainingBackgroundDto;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 添加心理老师
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class PsyteacherInfoParam extends PsyteacherBaseParam {
    @NotNull(message = "后台登录名不能为空")
    private String loginName ;
    //区域
    private List<Integer> regionList;
    @Valid
    @NotNull(message = "所属学校/班级/年级信息不能为空")
    private SchoolDto officeGradeClass;

    @NotNull(message = "专业职称不能为空")
    @Size(min = 1,message = "专业职称至少填写一个")
    //专业职称 用户填写的内容
    private LinkedHashSet<String> professionalTitles;
    @NotNull(message = "擅长领域不能为空")
    @Size(min = 1,message = "擅长领域至少填写一个")
    private LinkedHashSet<String> skills;
    @NotNull(message = "咨询寄语不能为空")
    @Length(min = 1,message = "咨询寄语内容不能为空")
    private String message;

    @NotNull(message = "个人简介不能为空")
    @Length(min = 1,message = "个人简介内容不能为空")
    private String summary;
    // 上传的资质图片URL地址
    private LinkedHashSet<String> naturals;
    // 教育背景
    private String education="";
    //受训背景
    private List<ConsultantTrainingBackgroundDto> trainingBackgrounds;

}
