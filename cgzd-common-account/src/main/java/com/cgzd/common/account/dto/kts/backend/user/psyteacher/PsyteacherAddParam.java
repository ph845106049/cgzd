package com.cgzd.common.account.dto.kts.backend.user.psyteacher;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/**
 * 添加心理咨询师
 * @author wangnan
 * @create 2022/1/19
 */
@Data
public class PsyteacherAddParam extends PsyteacherBaseParam {
    @NotNull(message = "后台登录名不能为空")
    private String loginName ;
    @NotNull(message = "后台登录密码不能为空")
    private String password;
    @NotNull(message = "机构不能为空")
    private  Integer orgId;
    @NotNull(message = "职称不能为空")
    @Size(min = 1,message = "职称至少填写一个")
    private Set<String> professionalTitles;
    @NotNull(message = "擅长领域不能为空")
    @Size(min = 1,message = "擅长领域至少填写一个")
    private Set<String> skills;
    @NotNull(message = "咨询寄语不能为空")
    @Length(min = 1,message = "咨询寄语内容不能为空")
    private String message;
    @NotNull(message = "个人简介不能为空")
    @Length(min = 1,message = "个人简介内容不能为空")

    private String summary;
    // 上传的资质图片URL地址
    private Set<String> naturals;
    // 教育背景
    private String education;
    //受训背景
    private List<PsyteacherTrainingBackgroundDto> trainingBackgrounds;

}
