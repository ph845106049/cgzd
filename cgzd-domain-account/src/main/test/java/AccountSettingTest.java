
import java.util.Date;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.user.account.SettingAccountInfoParam;
import com.cgzd.common.account.dto.kts.backend.user.account.UpdatePasswordParam;
import org.junit.Test;

import static java.lang.System.out;

/**
 * @author wangnan
 * @create 2022/3/17
 */
public class AccountSettingTest {

    @Test
    public void test(){
        SettingAccountInfoParam param = new SettingAccountInfoParam();
        param.setPhone("");
        param.setEmail("");
        param.setRealName("");
        param.setGender(0);
        param.setIdCard("");
        param.setBirthday(new Date());
        param.setAvatar("");
         out.println(JSONUtil.toJsonStr(param));

    }
    @Test
    public void test2(){
        UpdatePasswordParam param = new UpdatePasswordParam();
        param.setCurrentPwd("");
        param.setNewPwd("");
        param.setNewPwdAgain("");

        out.println(JSONUtil.toJsonStr(param));
    }
}
