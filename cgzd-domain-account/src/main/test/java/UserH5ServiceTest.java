import cn.hutool.json.JSONUtil;
import com.cgzd.AccountApplication;
import com.cgzd.common.pojo.base.vo.BaseResponse;
import com.cgzd.domain.account.service.kts.h5.user.KtsH5UserService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author dlkang
 * @create 2022/3/3 15:37
 * @description
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = AccountApplication.class)
@Slf4j
public class UserH5ServiceTest {

    @Autowired
    private KtsH5UserService ktsH5UserService;



    @Test
    public void UserDetail() {
        String uuid = "123";
        String source = "teacher";

        log.info(JSONUtil.toJsonStr(BaseResponse.success(ktsH5UserService.userDetail(uuid, source))));
    }
}
