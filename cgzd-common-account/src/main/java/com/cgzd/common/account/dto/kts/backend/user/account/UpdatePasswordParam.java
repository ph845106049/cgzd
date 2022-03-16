package com.cgzd.common.account.dto.kts.backend.user.account;

import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @author wangnan
 * @create 2022/3/16
 */
@Data
public class UpdatePasswordParam {
    @NotNull
    private String currentPwd;
    @NotNull(message = "新密码不能为空")
    @Min(value = 1,message = "密码内容不能为空")
    private String newPwd;
    @NotNull(message = "确认密码不能为空")
    private String newPwdAgain;

    @AssertTrue(message = "新密码与确认密码不一致")
    public boolean isMatch(){
        if (newPwdAgain == null) {
            return false;
        }
        return newPwdAgain.equals(newPwd);
    }
}
