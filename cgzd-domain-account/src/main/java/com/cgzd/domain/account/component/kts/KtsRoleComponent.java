package com.cgzd.domain.account.component.kts;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.xinli.feign.XinLIRoleFeign;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysRoleVO;
import com.ruoyi.system.api.enums.RoleEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.List;

import static java.lang.String.format;

/**
 * @author wangnan
 * @create 2022/3/21
 */
@Slf4j
@Component
public class KtsRoleComponent {
    @Resource
    private XinLIRoleFeign xinLIRoleFeign;

    /**
     * 给用户添加心理咨询师角色
     *
     * @param userId
     * @return
     */
    public BaseResponse grantUserConsultantRole(Integer userId) {
        BaseResponse baseResponse = insertUserRole(userId, RoleEnum.CONSULTANT);
        return baseResponse;
    }

    public void getRolesByUserId(Integer userId){
         final String methodName = "根据教育心理云userId获得角色";
        BaseResponse<List<SysRole>> roleByUserId = xinLIRoleFeign.getRoleByUserId(userId);

    }

    /**
     * 给用户添加心理老师角色
     *
     * @param userId
     * @return
     */
    public BaseResponse grantUserPsyTeacherRole(Integer userId) {
        BaseResponse baseResponse = insertUserRole(userId, RoleEnum.PSYTEACHER);
        return baseResponse;
    }
    private BaseResponse insertUserRole(Integer userId, RoleEnum roleEnum) {
        final String methodName = "调用xinLIRoleFeign给用户添加指定角色";
        SysRoleVO requestParam = new SysRoleVO();
        requestParam.setUserId(userId);
        requestParam.setRoleKey(roleEnum.getCode());
        try {
            BaseResponse baseResponse = xinLIRoleFeign.insertUserRole(requestParam);
            log.info("[{}] [完成] [baseResponse:{}][requestParam:{}]",
                    methodName, JSONUtil.toJsonStr(baseResponse), JSONUtil.toJsonStr(requestParam));
            return baseResponse;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [userId:%s] [roleEnum:%s] [requestParam:%s]",
                    methodName, userId, roleEnum, JSONUtil.toJsonStr(requestParam));
            log.error(errorMsg, e);
        }
        return BaseResponse.error(CodeConsEnum.Fail_CODE.getCode(), "操作失败");
    }

    /**
     * 给用户添加心理老师角色
     *
     * @param userId
     * @return
     */
    public BaseResponse grantUserPsyteacherRole(Integer userId) {
        BaseResponse baseResponse = insertUserRole(userId, RoleEnum.PSYTEACHER);
        return baseResponse;
    }

}
