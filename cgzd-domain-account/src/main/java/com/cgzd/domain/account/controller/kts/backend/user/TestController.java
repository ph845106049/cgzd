package com.cgzd.domain.account.controller.kts.backend.user;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.component.kts.KtsDeptComponent;
import com.cgzd.domain.account.controller.dto.LoginInfoDto;
import com.cgzd.xinli.feign.XinLIRoleFeign;
import com.google.common.collect.Lists;
import com.ruoyi.system.api.domain.ktsOrgsVo;
import com.ruoyi.system.api.vo.OrgsVo;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangnan
 * @create 2022/3/19
 */
@RestController
@Slf4j
@RequestMapping("/account/kts/backend/test")
public class TestController extends BackendBaseController {
    @Resource
    private XinLIRoleFeign xinLIRoleFeign;
    @Resource
    private KtsDeptComponent ktsDeptComponent;
    @Data
    public static class TestSchool {
        @NotNull
        private Integer schoolId;
        @NotNull
        private String graderName;
        @NotNull
        private String className;
    }

    @GetMapping("/testDataBorder")
    public BaseResponse testDataBorder(@RequestParam("orgId") Integer orgId) {
        final String methodName = "测试接口";
        LoginInfoDto loginInfo = getLoginInfo();
        OrgsVo orgsVo = new OrgsVo();
        orgsVo.setIds(Lists.newArrayList(orgId));
        log.info("[{}] [orgsVo:{}]", methodName, JSONUtil.toJsonStr(orgsVo));
        BaseResponse<List<ktsOrgsVo>> listBaseResponse = xinLIRoleFeign.listByIds(orgsVo);
        log.info("[{}] [orgsVo:{}] [listBaseResponse:{}]", methodName, JSONUtil.toJsonStr(orgsVo), JSONUtil.toJsonStr(listBaseResponse));
        return this.isDataAuthority(loginInfo, "tip信息");
    }

    @PostMapping("/testSchool")
    public BaseResponse testgenDeptInfoSearcherGraderWithClassBySchoolId(@RequestBody @Valid TestSchool testSchool) {
        Integer schoolId = testSchool.getSchoolId();
        String graderName = testSchool.getGraderName();
        String className = testSchool.getClassName();
        KtsDeptComponent.DeptInfoSearcher searcherGraderWithClass = ktsDeptComponent.genDeptInfoSearcherGraderWithClassBySchoolId(schoolId);
        DeptInfoDto classesByGradeNameAndClassName = searcherGraderWithClass.getClassesByGradeNameAndClassName(graderName, className);
        DeptInfoDto gradeByGradeName = searcherGraderWithClass.getGradeByGradeName(graderName);
        return BaseResponse.success(classesByGradeNameAndClassName);
    }

    @GetMapping("/testGradeIdClassId")
    public  BaseResponse testGradeIdClassId(@RequestParam("schoolId") Integer schoolId,@RequestParam("gradeId") Integer gradeId,@RequestParam("classId") Integer classId){
        KtsDeptComponent.DeptInfoSearcher deptInfoSearcher = ktsDeptComponent.genDeptInfoSearcherGraderWithClassBySchoolId(schoolId);
        DeptInfoDto infoDto = deptInfoSearcher.getClassesByGradeIdAndClassId(gradeId, classId);
        return BaseResponse.success(infoDto);
    }

}
