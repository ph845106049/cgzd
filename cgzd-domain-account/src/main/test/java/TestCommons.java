import cn.hutool.core.lang.UUID;
import org.junit.Test;

import java.util.StringJoiner;

/**
 * @author wangnan
 * @create 2022/2/12
 */
public class TestCommons {

    @Test
    public void test(){
        StringJoiner warnMsg = new StringJoiner(";",String.format("第%s行",1),";");
        System.out.println(warnMsg.length());
        System.out.println(UUID.randomUUID(true).getMostSignificantBits());
    }
}
