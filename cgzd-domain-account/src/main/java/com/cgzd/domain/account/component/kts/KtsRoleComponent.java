package com.cgzd.domain.account.component.kts;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.Enum.CodeConsEnum;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.xinli.feign.XinLIRoleFeign;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysRoleVO;
import com.ruoyi.system.api.enums.RoleEnum;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.ArrayList;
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

    @Data
    public static class RoleInfoFeign {
        private Long roleId;
        private String roleName;
        private String roleKey;
        private String status;
        private String delFlag;
    }

    /**
     * 根据userId获得对应角色信息
     *
     * @param userId
     * @return
     */
    public List<RoleInfoFeign> getRolesByUserId(Integer userId) {
        final String methodName = "根据教育心理云userId获得角色";
        try {
            BaseResponse<List<SysRole>> baseResponse = xinLIRoleFeign.getRoleByUserId(userId);
            log.info("[{}] [返回结果:{}] [userId:{}]", methodName, JSONUtil.toJsonStr(baseResponse), userId);
            List<SysRole> sysRoles = baseResponse.getData();
            if (CollectionUtils.isEmpty(sysRoles)) {
                return new ArrayList<>();
            }
            int size = sysRoles.size();
            List<RoleInfoFeign> infoFeigns = new ArrayList<>(size);
            for (SysRole sysRole : sysRoles) {
                RoleInfoFeign roleInfoFeign = convertSysRole(sysRole);
                infoFeigns.add(roleInfoFeign);
            }
            log.info("[{}] [完成] [infoFeigns:{}] [userId:{}]", methodName, JSONUtil.toJsonStr(infoFeigns), infoFeigns);
            return infoFeigns;
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [userId:%s]", methodName, userId);
            log.error(errorMsg, e);
        }
        return new ArrayList<>();
    }

    private RoleInfoFeign convertSysRole(SysRole sysRole) {
        RoleInfoFeign roleInfoFeign = new RoleInfoFeign();
        roleInfoFeign.setRoleId(sysRole.getRoleId());
        roleInfoFeign.setRoleName(sysRole.getRoleName());
        roleInfoFeign.setRoleKey(sysRole.getRoleKey());
        roleInfoFeign.setStatus(sysRole.getStatus());
        roleInfoFeign.setDelFlag(sysRole.getDelFlag());

        return roleInfoFeign;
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
